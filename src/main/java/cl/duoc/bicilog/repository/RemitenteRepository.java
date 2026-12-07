package cl.duoc.bicilog.repository;

import cl.duoc.bicilog.dao.EnvioDAO;
import cl.duoc.bicilog.dao.EnvioMySQLDAO;
import cl.duoc.bicilog.dao.PersistenciaException;
import cl.duoc.bicilog.dao.RemitenteDAO;
import cl.duoc.bicilog.dao.RemitenteMySQLDAO;
import cl.duoc.bicilog.model.OrdenEnvio;
import cl.duoc.bicilog.model.Remitente;
import java.util.List;

public class RemitenteRepository {

    private final RemitenteDAO remitenteDAO;
    private final EnvioDAO envioDAO;

    public RemitenteRepository() {
        this.remitenteDAO = new RemitenteMySQLDAO();
        this.envioDAO = new EnvioMySQLDAO();
    }

    public RemitenteRepository(RemitenteDAO remitenteDAO, EnvioDAO envioDAO) {
        this.remitenteDAO = remitenteDAO;
        this.envioDAO = envioDAO;
    }

    public List<Remitente> obtenerTodos() throws PersistenciaException {
        return remitenteDAO.obtenerTodos();
    }

    public Remitente buscarPorCodigo(String codigoRemitente) throws PersistenciaException {
        if (codigoRemitente == null || codigoRemitente.isBlank()) {
            throw new PersistenciaException("El código del remitente es obligatorio.");
        }
        return remitenteDAO.buscarPorCodigo(codigoRemitente.trim());
    }

    public void guardar(Remitente remitente) throws PersistenciaException {
        if (remitente == null) {
            throw new PersistenciaException("El remitente no puede ser nulo.");
        }

        Remitente existente = remitenteDAO.buscarPorCodigo(remitente.getCodigoRemitente());
        if (existente != null) {
            throw new PersistenciaException("Ya existe un remitente con el código: " + remitente.getCodigoRemitente());
        }

        remitenteDAO.insertar(remitente);
    }

    public void actualizar(Remitente remitente) throws PersistenciaException {
        if (remitente == null) {
            throw new PersistenciaException("El remitente no puede ser nulo.");
        }

        Remitente existente = remitenteDAO.buscarPorCodigo(remitente.getCodigoRemitente());
        if (existente == null) {
            throw new PersistenciaException("No se encontró el remitente para actualizar: " + remitente.getCodigoRemitente());
        }

        remitenteDAO.actualizar(remitente);
    }

    public void eliminar(String codigoRemitente) throws PersistenciaException {
        if (codigoRemitente == null || codigoRemitente.isBlank()) {
            throw new PersistenciaException("El código del remitente es obligatorio.");
        }

        String codigoLimpio = codigoRemitente.trim();

        // Verifica si el remitente tiene órdenes asociadas antes de intentar borrar en MySQL
        List<OrdenEnvio> ordenes = envioDAO.obtenerTodos();
        boolean tieneOrdenes = ordenes.stream()
                .anyMatch(o -> o.getRemitente() != null
                        && codigoLimpio.equalsIgnoreCase(o.getRemitente().getCodigoRemitente()));

        if (tieneOrdenes) {
            throw new PersistenciaException("No se puede eliminar el remitente " + codigoLimpio
                    + " porque tiene órdenes de envío registradas.");
        }

        remitenteDAO.eliminar(codigoLimpio);
    }
}