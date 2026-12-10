package cl.duoc.reMusic.repository;

import cl.duoc.reMusic.dao.DiscoDAO;
import cl.duoc.reMusic.dao.PersistenciaException;
import cl.duoc.reMusic.model.Consignador;
import cl.duoc.reMusic.model.Disco;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class DiscoRepository {

    private final DiscoDAO dao;
    private final ObservableList<Disco> discos = FXCollections.observableArrayList();

    public DiscoRepository(DiscoDAO dao) {
        if (dao == null) {
            throw new IllegalArgumentException("El repositorio necesita un DAO.");
        }
        this.dao = dao;
    }

    public ObservableList<Disco> getDiscos() {
        return discos;
    }

    public void cargar() throws PersistenciaException {
        discos.setAll(dao.obtenerTodos());
    }

    public void registrar(Disco disco) throws PersistenciaException {
        if (disco == null) {
            throw new PersistenciaException("No se pudo registrar: disco no informado.");
        }
        if (existeCodigo(disco.getCodigo())) {
            throw new PersistenciaException("Ya existe un disco con el código " + disco.getCodigo() + ".");
        }
        dao.insertar(disco);
        discos.add(disco);
    }

    public void editar(Disco disco) throws PersistenciaException {
        if (disco == null) {
            throw new PersistenciaException("No se pudo editar: disco no informado.");
        }
        int posicion = buscarPosicion(disco.getCodigo());
        if (posicion < 0) {
            throw new PersistenciaException("No se encontró el disco " + disco.getCodigo() + ".");
        }
        dao.actualizar(disco);
        discos.set(posicion, disco);
    }

    public void eliminar(Disco disco) throws PersistenciaException {
        if (disco == null) {
            throw new PersistenciaException("No se pudo eliminar: disco no informado.");
        }
        dao.eliminar(disco.getCodigo());
        discos.removeIf(d -> d.getCodigo().equals(disco.getCodigo()));
    }

    public void registrarConsignadorSiNoExiste(Consignador consignador) throws PersistenciaException {
        if (consignador == null) {
            throw new PersistenciaException("Consignador no informado.");
        }
        for (Consignador existente : dao.obtenerConsignadores()) {
            if (existente.getRut().equals(consignador.getRut())) {
                return;
            }
        }
        dao.insertarConsignador(consignador);
    }

    public boolean existeCodigo(String codigo) {
        return buscarPosicion(codigo) >= 0;
    }

    public int cantidadDeDiscos(String rutConsignador) {
        int cantidad = 0;
        for (Disco d : discos) {
            if (d.getConsignador().getRut().equals(rutConsignador)) {
                cantidad++;
            }
        }
        return cantidad;
    }

    public double calcularPrecioVenta(Disco disco) {
        return disco.calcularPrecio(cantidadDeDiscos(disco.getConsignador().getRut()));
    }

    private int buscarPosicion(String codigo) {
        for (int i = 0; i < discos.size(); i++) {
            if (discos.get(i).getCodigo().equals(codigo)) {
                return i;
            }
        }
        return -1;
    }
}
