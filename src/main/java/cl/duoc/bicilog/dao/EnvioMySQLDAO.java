package cl.duoc.bicilog.dao;

import cl.duoc.bicilog.conexion.*;
import cl.duoc.bicilog.model.*;

import java.sql.*;
import java.util.*;

public class EnvioMySQLDAO implements EnvioDAO{
    @Override
    public List<OrdenEnvio> obtenerTodos() throws PersistenciaException {
        List<OrdenEnvio> envios = new ArrayList<>();
        return envios;
    }

    @Override
    public void insertar(OrdenEnvio envios) throws PersistenciaException {

    }

    @Override
    public void actualizar(OrdenEnvio envios) throws PersistenciaException {

    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {

    }
}
