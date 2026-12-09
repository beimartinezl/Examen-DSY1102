package cl.duoc.bicilog.conexion;

import cl.duoc.bicilog.conexion.ConexionBD;
import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexion {

    public static void main(String[] args) {

        try (Connection conexion = ConexionBD.getConnection()) {

            if (conexion != null && conexion.isValid(3)) {
                System.out.println("¡CONEXIÓN EXITOSA!");
                System.out.println("Base de datos: "
                        + conexion.getCatalog());
            }

        } catch (SQLException e) {
            System.out.println("ERROR DE CONEXIÓN:");
            e.printStackTrace();
        }
    }
}