package cl.duoc.bicilog.dao;

import cl.duoc.bicilog.conexion.ConexionBD;
import cl.duoc.bicilog.model.Remitente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RemitenteMySQLDAO implements RemitenteDAO {

    @Override
    public List<Remitente> obtenerTodos() throws PersistenciaException {
        List<Remitente> lista = new ArrayList<>();
        Connection conexion = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conexion = ConexionBD.getConnection();
            String query = "SELECT codigo_remitente, nombre, apellido, telefono, correo, direccion "
                    + "FROM remitente ORDER BY codigo_remitente";
            ps = conexion.prepareStatement(query);
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapearRemitente(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener los remitentes", e);
        } finally {
            cerrarRecursos(conexion, ps, rs);
        }
        return lista;
    }

    @Override
    public Remitente buscarPorCodigo(String codigoRemitente) throws PersistenciaException {
        if (codigoRemitente == null || codigoRemitente.isBlank()) {
            throw new PersistenciaException("El código del remitente es obligatorio.");
        }
        Connection conexion = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conexion = ConexionBD.getConnection();
            String query = "SELECT codigo_remitente, nombre, apellido, telefono, correo, direccion "
                    + "FROM remitente WHERE codigo_remitente = ?";
            ps = conexion.prepareStatement(query);
            ps.setString(1, codigoRemitente.trim());
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapearRemitente(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el remitente: " + codigoRemitente, e);
        } finally {
            cerrarRecursos(conexion, ps, rs);
        }
    }

    @Override
    public void insertar(Remitente remitente) throws PersistenciaException {
        if (remitente == null) {
            throw new PersistenciaException("El remitente no puede ser nulo.");
        }
        Connection conexion = null;
        PreparedStatement ps = null;
        try {
            conexion = ConexionBD.getConnection();
            String query = "INSERT INTO remitente "
                    + "(codigo_remitente, nombre, apellido, telefono, correo, direccion) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
            ps = conexion.prepareStatement(query);
            ps.setString(1, remitente.getCodigoRemitente());
            ps.setString(2, remitente.getNombre());
            ps.setString(3, remitente.getApellido());
            ps.setString(4, remitente.getTelefono());
            ps.setString(5, remitente.getCorreo());
            ps.setString(6, remitente.getDireccion());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo insertar el remitente.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar el remitente", e);
        } finally {
            cerrarRecursos(conexion, ps, null);
        }
    }

    @Override
    public void actualizar(Remitente remitente) throws PersistenciaException {
        if (remitente == null) {
            throw new PersistenciaException("El remitente no puede ser nulo.");
        }
        Connection conexion = null;
        PreparedStatement ps = null;
        try {
            conexion = ConexionBD.getConnection();
            String query = "UPDATE remitente SET nombre = ?, apellido = ?, telefono = ?, "
                    + "correo = ?, direccion = ? WHERE codigo_remitente = ?";
            ps = conexion.prepareStatement(query);
            ps.setString(1, remitente.getNombre());
            ps.setString(2, remitente.getApellido());
            ps.setString(3, remitente.getTelefono());
            ps.setString(4, remitente.getCorreo());
            ps.setString(5, remitente.getDireccion());
            ps.setString(6, remitente.getCodigoRemitente());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("Remitente no encontrado para actualizar: " + remitente.getCodigoRemitente());
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el remitente", e);
        } finally {
            cerrarRecursos(conexion, ps, null);
        }
    }

    @Override
    public void eliminar(String codigoRemitente) throws PersistenciaException {
        if (codigoRemitente == null || codigoRemitente.isBlank()) {
            throw new PersistenciaException("El código del remitente es obligatorio.");
        }
        Connection conexion = null;
        PreparedStatement ps = null;
        try {
            conexion = ConexionBD.getConnection();
            String query = "DELETE FROM remitente WHERE codigo_remitente = ?";
            ps = conexion.prepareStatement(query);
            ps.setString(1, codigoRemitente.trim());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("Remitente no encontrado: " + codigoRemitente);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el remitente", e);
        } finally {
            cerrarRecursos(conexion, ps, null);
        }
    }

    private Remitente mapearRemitente(ResultSet rs) throws SQLException {
        Remitente remitente = new Remitente();
        remitente.setCodigoRemitente(rs.getString("codigo_remitente"));
        remitente.setNombre(rs.getString("nombre"));
        remitente.setApellido(rs.getString("apellido"));
        remitente.setTelefono(rs.getString("telefono"));
        remitente.setCorreo(rs.getString("correo"));
        remitente.setDireccion(rs.getString("direccion"));
        return remitente;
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