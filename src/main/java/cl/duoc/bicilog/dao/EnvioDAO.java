package cl.duoc.bicilog.dao;

import cl.duoc.bicilog.model.OrdenEnvio;

import java.util.List;

public interface EnvioDAO {
    List<OrdenEnvio> obtenerTodos() throws PersistenciaException;
    void insertar(OrdenEnvio envios) throws PersistenciaException;
    void actualizar(OrdenEnvio envios) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
}
