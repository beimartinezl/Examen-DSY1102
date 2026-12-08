package cl.duoc.bicilog.repository;

import cl.duoc.bicilog.dao.*;
import cl.duoc.bicilog.model.*;
import java.util.*;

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
            throw new PersistenciaException("La orden de envio no puede ser Null");
        }
        if (orden.getRemitente() == null) {
            throw new PersistenciaException("La orden debe tener un remitente");
        }
        if (!orden.getEstado().equals("Pendiente")) {
            throw new PersistenciaException("El estado inicial debe ser Pendiente");
        }
        validarLimite(orden, false);
        envioDAO.insertar(orden);
    }
    public void actualizar(OrdenEnvio orden) throws PersistenciaException {

        if (orden == null) {
            throw new PersistenciaException("La orden de envío no puede ser nula.");
        }

        if (orden.getRemitente() == null) {
            throw new PersistenciaException("Debe asignar un remitente a la orden.");
        }
        validarLimite(orden, true);
        envioDAO.actualizar(orden);
    }

    public void eliminar(String codigo) throws PersistenciaException {
        if (codigo == null || codigo.isBlank()) {
            throw new PersistenciaException("La orden debe tener codigo");
        }
        envioDAO.eliminar(codigo.trim());
    }

    private void validarLimite(OrdenEnvio orden, boolean actualizando) {
        int documentos = 0;
        int paquetes = 0;

        if (!orden.getEstado().equals("Finalizada")) {
            List<OrdenEnvio> lista = envioDAO.obtenerTodos();
            for (OrdenEnvio envio : lista) {
                if (actualizando && envio.getCodigo().equals(orden.getCodigo())) {
                    continue;
                }
                if (!envio.getEstado().equals("Finalizada")) {
                    if (envio instanceof EnvioDocumentos) {
                        documentos++;
                    } else if (envio instanceof EnvioPaquetes) {
                        paquetes++;
                    }
                }
            }
            if (orden instanceof EnvioDocumentos && documentos >= 10) {
                throw new PersistenciaException("No se pueden enviar mas documentos");
            }
            if (orden instanceof EnvioPaquetes && paquetes >= 8) {
                throw new PersistenciaException("No se pueden enviar mas paquetes");
            }
        }
    }
}