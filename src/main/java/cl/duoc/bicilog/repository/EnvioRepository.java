package cl.duoc.bicilog.repository;

import cl.duoc.bicilog.dao.EnvioDAO;
import cl.duoc.bicilog.dao.EnvioMySQLDAO;
import cl.duoc.bicilog.dao.PersistenciaException;
import cl.duoc.bicilog.model.OrdenEnvio;
import java.util.List;

public class EnvioRepository {

    private final EnvioDAO envioDAO;

    public EnvioRepository() {
        this.envioDAO = new EnvioMySQLDAO();
    }

    public EnvioRepository(EnvioDAO envioDAO) {
        this.envioDAO = envioDAO;
    }

    public List<OrdenEnvio> obtenerTodos() throws PersistenciaException {
        return envioDAO.obtenerTodos();
    }

    public void guardar(OrdenEnvio orden) throws PersistenciaException {
        if (orden == null) {
            throw new PersistenciaException("La orden de envío no puede ser nula.");
        }
        if (orden.getRemitente() == null) {
            throw new PersistenciaException("Debe asignar un remitente a la orden.");
        }
        envioDAO.insertar(orden);
    }

    public void actualizar(OrdenEnvio orden) throws PersistenciaException {
        if (orden == null) {
            throw new PersistenciaException("La orden de envío no puede ser nula.");
        }
        if (orden.getRemitente() == null) {
            throw new PersistenciaException("Debe asignar un remitente a la orden.");
        }
        envioDAO.actualizar(orden);
    }

    public void eliminar(String codigo) throws PersistenciaException {
        if (codigo == null || codigo.isBlank()) {
            throw new PersistenciaException("El código de la orden es obligatorio.");
        }
        envioDAO.eliminar(codigo.trim());
    }
}