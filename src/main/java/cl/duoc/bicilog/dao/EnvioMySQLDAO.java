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
        PreparedStatement bus = null;
        ResultSet rs = null;

        try {
            conexion = ConexionBD.getConnection();

            String query = "SELECT * FROM envio ORDER BY codigo";

            bus = conexion.prepareStatement(query);
            rs = bus.executeQuery();

            while (rs.next()) {

                String codigo = rs.getString("codigo");
                String descripcion = rs.getString("descripcion");
                int cantidadEnvios = rs.getInt("cantidad_envios");
                String estado = rs.getString("estado");
                String tipo = rs.getString("tipo");

                String codigoRemitente = rs.getString("codigo_remitente");

                Remitente remitente = obtenerRemitente(conexion, codigoRemitente);

                if (tipo.equals("EnvioDocumentos")) {

                    int kilometro = rs.getInt("kilometro");
                    boolean prioridad = rs.getBoolean("prioridad");

                    EnvioDocumentos documento = new EnvioDocumentos(
                            codigo, descripcion, cantidadEnvios,
                            estado, remitente, kilometro, prioridad);

                    lista.add(documento);

                } else if (tipo.equals("EnvioPaquetes")) {

                    boolean proteccion = rs.getBoolean("proteccion");
                    boolean tamaño = rs.getBoolean("tamano");

                    EnvioPaquetes paquete = new EnvioPaquetes(
                            codigo, descripcion, cantidadEnvios,
                            estado, remitente, proteccion, tamaño);

                    lista.add(paquete);

                } else {
                    throw new PersistenciaException("Tipo de envio desconocido");
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener los envios", e);
        } finally {
            cerrarRecursos(conexion, bus, rs);
        }

        return lista;
    }


    private Remitente obtenerRemitente(Connection conexion, String codigoRemitente)
            throws SQLException {

        PreparedStatement bus = null;
        ResultSet rs = null;

        try {
            String query = "SELECT * FROM remitente WHERE codigo_remitente=?";

            bus = conexion.prepareStatement(query);
            bus.setString(1, codigoRemitente);

            rs = bus.executeQuery();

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
                throw new PersistenciaException("Remitente no encontrado");
            }

        } finally {
            cerrarRecursos(null, bus, rs);
        }
    }


    @Override
    public void insertar(OrdenEnvio envios) throws PersistenciaException {

        Connection conexion = null;
        PreparedStatement ins = null;

        try {
            conexion = ConexionBD.getConnection();

            String query = "INSERT INTO envio "
                    + "(codigo, descripcion, cantidad_envios, estado, "
                    + "codigo_remitente, tipo, kilometro, prioridad, "
                    + "tamano, proteccion) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            ins = conexion.prepareStatement(query);

            ins.setString(1, envios.getCodigo());
            ins.setString(2, envios.getDescripcion());
            ins.setInt(3, envios.getCantidadEnvios());
            ins.setString(4, envios.getEstado());
            ins.setString(5, envios.getRemitente().getCodigoRemitente());

            if (envios instanceof EnvioDocumentos) {

                EnvioDocumentos documento = (EnvioDocumentos) envios;

                ins.setString(6, "EnvioDocumentos");
                ins.setInt(7, documento.getKilometro());
                ins.setBoolean(8, documento.isPrioridad());
                ins.setNull(9, Types.BOOLEAN);
                ins.setNull(10, Types.BOOLEAN);

            } else if (envios instanceof EnvioPaquetes) {

                EnvioPaquetes paquete = (EnvioPaquetes) envios;

                ins.setString(6, "EnvioPaquetes");
                ins.setNull(7, Types.INTEGER);
                ins.setNull(8, Types.BOOLEAN);
                ins.setBoolean(9, paquete.isTamaño());
                ins.setBoolean(10, paquete.isProteccion());

            } else {
                throw new PersistenciaException("Tipo de envio desconocido");
            }

            int filas = ins.executeUpdate();

            if (filas == 0) {
                throw new PersistenciaException("No se pudo insertar el envio");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar el envio", e);
        } finally {
            cerrarRecursos(conexion, ins, null);
        }
    }


    @Override
    public void actualizar(OrdenEnvio envios) throws PersistenciaException {

        Connection conexion = null;
        PreparedStatement upd = null;

        try {
            conexion = ConexionBD.getConnection();

            String query = "UPDATE envio SET descripcion=?, "
                    + "cantidad_envios=?, estado=?, codigo_remitente=?, "
                    + "tipo=?, kilometro=?, prioridad=?, tamano=?, "
                    + "proteccion=? WHERE codigo=?";

            upd = conexion.prepareStatement(query);

            upd.setString(1, envios.getDescripcion());
            upd.setInt(2, envios.getCantidadEnvios());
            upd.setString(3, envios.getEstado());
            upd.setString(4, envios.getRemitente().getCodigoRemitente());

            if (envios instanceof EnvioDocumentos) {

                EnvioDocumentos documento = (EnvioDocumentos) envios;

                upd.setString(5, "EnvioDocumentos");
                upd.setInt(6, documento.getKilometro());
                upd.setBoolean(7, documento.isPrioridad());
                upd.setNull(8, Types.BOOLEAN);
                upd.setNull(9, Types.BOOLEAN);

            } else if (envios instanceof EnvioPaquetes) {

                EnvioPaquetes paquete = (EnvioPaquetes) envios;

                upd.setString(5, "EnvioPaquetes");
                upd.setNull(6, Types.INTEGER);
                upd.setNull(7, Types.BOOLEAN);
                upd.setBoolean(8, paquete.isTamaño());
                upd.setBoolean(9, paquete.isProteccion());

            } else {
                throw new PersistenciaException("Tipo de envio desconocido");
            }

            upd.setString(10, envios.getCodigo());

            int filas = upd.executeUpdate();

            if (filas == 0) {
                throw new PersistenciaException("No se pudo actualizar el envio");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el envio", e);
        } finally {
            cerrarRecursos(conexion, upd, null);
        }
    }


    @Override
    public void eliminar(String codigo) throws PersistenciaException {

        Connection conexion = null;
        PreparedStatement del = null;

        try {
            conexion = ConexionBD.getConnection();

            String query = "DELETE FROM envio WHERE codigo=?";

            del = conexion.prepareStatement(query);
            del.setString(1, codigo);

            int filas = del.executeUpdate();

            if (filas == 0) {
                throw new PersistenciaException("Envio no encontrado");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el envio", e);
        } finally {
            cerrarRecursos(conexion, del, null);
        }
    }


    private void cerrarRecursos(Connection conexion,
                                PreparedStatement ps,
                                ResultSet rs) {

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