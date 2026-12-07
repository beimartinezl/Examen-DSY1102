package cl.duoc.bicilog.dao;

import cl.duoc.bicilog.model.Remitente;

import java.util.List;

public interface RemitenteDAO {
    List<Remitente> obtenerTodos() throws PersistenciaException;
    Remitente buscarPorCodigo(String codigoRemitente) throws PersistenciaException;
    void insertar(Remitente remitente) throws PersistenciaException;
    void actualizar(Remitente remitente) throws PersistenciaException;
    void eliminar(String codigoRemitente) throws PersistenciaException;
}
