package cl.duoc.bicilog.dao;

import cl.duoc.bicilog.conexion.ConexionBD;
import cl.duoc.bicilog.model.*;
import java.sql.*;
import java.util.*;

public class EnvioMySQLDAO implements EnvioDAO {

    @Override
    public List<OrdenEnvio> obtenerTodos() throws PersistenciaException {
        List<OrdenEnvio> lista = new ArrayList<>();
        Connection conexion = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conexion = ConexionBD.getConnection();
            String query = "SELECT o.codigo, "
                    + "o.descripcion, "
                    + "o.cantidad_envios, "
                    + "o.estado, o.tipo,"
                    + " o.codigo_remitente, "
                    + "d.kilometro, d.prioridad, p.tamano, p.proteccion "
                    + "FROM orden_envio o "
                    + "LEFT JOIN envio_documentos d ON o.codigo = d.codigo "
                    + "LEFT JOIN envio_paquetes p ON o.codigo = p.codigo "
                    + "ORDER BY o.codigo";
            ps = conexion.prepareStatement(query);
            rs = ps.executeQuery();
            while (rs.next()) {
                String codigo = rs.getString("codigo");
                String descripcion = rs.getString("descripcion");
                int cantidadEnvios = rs.getInt("cantidad_envios");
                String estado = rs.getString("estado");
                String tipo = rs.getString("tipo");
                String codigoRemitente = rs.getString("codigo_remitente");
                Remitente remitente = obtenerRemitente(conexion, codigoRemitente);
                if ("EnvioDocumentos".equals(tipo)) {
                    int kilometro = rs.getInt("kilometro");
                    boolean prioridad = rs.getBoolean("prioridad");
                    EnvioDocumentos documento = new EnvioDocumentos(
                            codigo, descripcion, cantidadEnvios,
                            estado, remitente, kilometro, prioridad
                    );
                    lista.add(documento);
                } else if ("EnvioPaquetes".equals(tipo)) {
                    boolean proteccion = rs.getBoolean("proteccion");
                    boolean tamano = rs.getBoolean("tamano");
                    EnvioPaquetes paquete = new EnvioPaquetes(
                            codigo, descripcion, cantidadEnvios,
                            estado, remitente, proteccion, tamano
                    );
                    lista.add(paquete);
                } else {
                    throw new PersistenciaException("Tipo de envio desconocido: " + tipo);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener los envios", e);
        } finally {
            cerrarRecursos(conexion, ps, rs);
        }
        return lista;
    }

    private Remitente obtenerRemitente(Connection conexion, String codigoRemitente)
            throws SQLException, PersistenciaException {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            String query = "SELECT codigo_remitente, nombre, apellido, telefono, correo, direccion "
                    + "FROM remitente WHERE codigo_remitente = ?";
            ps = conexion.prepareStatement(query);
            ps.setString(1, codigoRemitente);
            rs = ps.executeQuery();
            if (rs.next()) {
                Remitente remitente = new Remitente();
                remitente.setCodigoRemitente(rs.getString("codigo_remitente"));
                remitente.setNombre(rs.getString("nombre"));
                remitente.setApellido(rs.getString("apellido"));
                remitente.setTelefono(rs.getString("telefono"));
                remitente.setCorreo(rs.getString("correo"));
                remitente.setDireccion(rs.getString("direccion"));
                return remitente;
            } else {
                throw new PersistenciaException("Remitente no encontrado: " + codigoRemitente);
            }
        } finally {
            cerrarRecursos(null, ps, rs);
        }
    }
    @Override
    public void insertar(OrdenEnvio envio) throws PersistenciaException {
        if (envio == null || envio.getRemitente() == null) {
            throw new PersistenciaException("La orden y su remitente son obligatorios.");
        }
        Connection conexion = null;
        PreparedStatement psOrden = null;
        PreparedStatement psDetalle = null;
        try {
            conexion = ConexionBD.getConnection();
            conexion.setAutoCommit(false);
            String sqlOrden = "INSERT INTO orden_envio "
                    + "(codigo, descripcion, cantidad_envios, estado, tipo, codigo_remitente) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
            psOrden = conexion.prepareStatement(sqlOrden);
            psOrden.setString(1, envio.getCodigo());
            psOrden.setString(2, envio.getDescripcion());
            psOrden.setInt(3, envio.getCantidadEnvios());
            psOrden.setString(4, envio.getEstado());
            psOrden.setString(6, envio.getRemitente().getCodigoRemitente());
            if (envio instanceof EnvioDocumentos) {
                EnvioDocumentos doc = (EnvioDocumentos) envio;
                psOrden.setString(5, "EnvioDocumentos");
                int filasOrden = psOrden.executeUpdate();
                if (filasOrden == 0) {
                    throw new PersistenciaException("No se pudo registrar la orden");
                }
                String sqlDoc = "INSERT INTO envio_documentos (codigo, kilometro, prioridad) VALUES (?, ?, ?)";
                psDetalle = conexion.prepareStatement(sqlDoc);
                psDetalle.setString(1, doc.getCodigo());
                psDetalle.setInt(2, doc.getKilometro());
                psDetalle.setBoolean(3, doc.isPrioridad());
                int filasDetalle = psDetalle.executeUpdate();
                if (filasDetalle == 0) {
                    throw new PersistenciaException("No se pudo registrar el detalle");
                }
            } else if (envio instanceof EnvioPaquetes) {
                EnvioPaquetes paq = (EnvioPaquetes) envio;
                psOrden.setString(5, "EnvioPaquetes");
                int filasOrden = psOrden.executeUpdate();
                if (filasOrden == 0) {
                    throw new PersistenciaException("No se pudo registrar la orden");
                }
                String sqlPaq = "INSERT INTO envio_paquetes (codigo, tamano, proteccion) VALUES (?, ?, ?)";
                psDetalle = conexion.prepareStatement(sqlPaq);
                psDetalle.setString(1, paq.getCodigo());
                psDetalle.setBoolean(2, paq.isTamaño());
                psDetalle.setBoolean(3, paq.isProteccion());
                int filasDetalle = psDetalle.executeUpdate();
                if (filasDetalle == 0) {
                    throw new PersistenciaException("No se pudo registrar el detalle");
                }
            } else {
                throw new PersistenciaException("Tipo de envio desconocido.");
            }
            conexion.commit();
        } catch (SQLException | PersistenciaException e) {
            rollbackSeguro(conexion);
            if (e instanceof PersistenciaException) {
                throw (PersistenciaException) e;
            }
            throw new PersistenciaException("Error al insertar el envio", e);
        } finally {
            restaurarAutoCommit(conexion);
            cerrarRecursos(null, psDetalle, null);
            cerrarRecursos(conexion, psOrden, null);
        }
    }
    @Override
    public void actualizar(OrdenEnvio envio) throws PersistenciaException {
        if (envio == null || envio.getRemitente() == null) {
            throw new PersistenciaException("La orden y su remitente son obligatorios.");
        }
        Connection conexion = null;
        PreparedStatement psOrden = null;
        PreparedStatement psDetalle = null;
        try {
            conexion = ConexionBD.getConnection();
            conexion.setAutoCommit(false);
            String sqlOrden = "UPDATE orden_envio SET descripcion = ?, cantidad_envios = ?, "
                    + "estado = ?, tipo = ?, codigo_remitente = ? WHERE codigo = ?";
            psOrden = conexion.prepareStatement(sqlOrden);
            psOrden.setString(1, envio.getDescripcion());
            psOrden.setInt(2, envio.getCantidadEnvios());
            psOrden.setString(3, envio.getEstado());
            psOrden.setString(5, envio.getRemitente().getCodigoRemitente());
            psOrden.setString(6, envio.getCodigo());
            int filasOrden = 0;
            if (envio instanceof EnvioDocumentos) {
                EnvioDocumentos doc = (EnvioDocumentos) envio;
                psOrden.setString(4, "EnvioDocumentos");
                filasOrden = psOrden.executeUpdate();
                String sqlDoc = "UPDATE envio_documentos SET kilometro = ?, prioridad = ? WHERE codigo = ?";
                psDetalle = conexion.prepareStatement(sqlDoc);
                psDetalle.setInt(1, doc.getKilometro());
                psDetalle.setBoolean(2, doc.isPrioridad());
                psDetalle.setString(3, doc.getCodigo());
                int filasDetalle = psDetalle.executeUpdate();
                if (filasDetalle == 0) {
                    throw new PersistenciaException("No se pudo actualizar el detalle");
                }
            } else if (envio instanceof EnvioPaquetes) {
                EnvioPaquetes paq = (EnvioPaquetes) envio;
                psOrden.setString(4, "EnvioPaquetes");
                filasOrden = psOrden.executeUpdate();
                String sqlPaq = "UPDATE envio_paquetes SET tamano = ?, proteccion = ? WHERE codigo = ?";
                psDetalle = conexion.prepareStatement(sqlPaq);
                psDetalle.setBoolean(1, paq.isTamaño());
                psDetalle.setBoolean(2, paq.isProteccion());
                psDetalle.setString(3, paq.getCodigo());
                int filasDetalle = psDetalle.executeUpdate();
                if (filasDetalle == 0) {
                    throw new PersistenciaException("No se pudo actualizar el detalle");
                }
            } else {
                throw new PersistenciaException("Tipo de envio desconocido.");
            }
            if (filasOrden == 0) {
                throw new PersistenciaException("No se encontro el envio para actualizar: " + envio.getCodigo());
            }
            conexion.commit();

        } catch (SQLException | PersistenciaException e) {
            rollbackSeguro(conexion);
            if (e instanceof PersistenciaException) {
                throw (PersistenciaException) e;
            }
            throw new PersistenciaException("Error al actualizar el envio", e);
        } finally {
            restaurarAutoCommit(conexion);
            cerrarRecursos(null, psDetalle, null);
            cerrarRecursos(conexion, psOrden, null);
        }
    }
    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        Connection conexion = null;
        PreparedStatement ps = null;

        try {
            conexion = ConexionBD.getConnection();

            String query = "DELETE FROM orden_envio WHERE codigo = ?";
            ps = conexion.prepareStatement(query);
            ps.setString(1, codigo);

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("Envio no encontrado: " + codigo);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el envio", e);
        } finally {
            cerrarRecursos(conexion, ps, null);
        }
    }
    private void rollbackSeguro(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.rollback();
            } catch (SQLException ignored) {
            }
        }
    }
    private void restaurarAutoCommit(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
        }
    }

    private void cerrarRecursos(Connection conexion, PreparedStatement ps, ResultSet rs) {
        try {
            if (rs != null) {
                rs.close();
            }
        } catch (SQLException e) {
            System.out.println("Error al cerrar ResultSet");
        }
        try {
            if (ps != null) {
                ps.close();
            }
        } catch (SQLException e) {
            System.out.println("Error al cerrar PreparedStatement");
        }
        try {
            if (conexion != null) {
                conexion.close();
            }
        } catch (SQLException e) {
            System.out.println("Error al cerrar conexion");
        }
    }
}