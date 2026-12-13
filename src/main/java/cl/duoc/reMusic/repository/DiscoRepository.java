package cl.duoc.reMusic.repository;

import cl.duoc.reMusic.dao.DiscoDAO;
import cl.duoc.reMusic.dao.PersistenciaException;
import cl.duoc.reMusic.model.Consignador;
import cl.duoc.reMusic.model.Disco;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.util.ListIterator;

public class DiscoRepository {

    private final DiscoDAO dao;
    private final ObservableList<Disco> discos =
            FXCollections.observableArrayList();

    public DiscoRepository(DiscoDAO dao) {
        if (dao == null) {
            throw new IllegalArgumentException("El repositorio necesita un DAO.");
        }
        this.dao = dao;
    }

    private boolean existeCodigo(String codigo) {
        return discos.stream().anyMatch(d -> d.getCodigo().equals(codigo));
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
        if (!existeCodigo(disco.getCodigo())) {
            throw new PersistenciaException("No se encontró el disco " + disco.getCodigo() + ".");
        }
        dao.actualizar(disco);
        ListIterator<Disco> it = discos.listIterator();
        while (it.hasNext()) {
            if (it.next().getCodigo().equals(disco.getCodigo())) {
                it.set(disco);
                break;
            }
        }
    }

    public void eliminar(Disco disco) throws PersistenciaException {
        if (disco == null) {
            throw new PersistenciaException("No se pudo eliminar: disco no informado.");
        }
        dao.eliminar(disco.getCodigo());
        discos.removeIf(d -> d.getCodigo().equals(disco.getCodigo()));
    }
    public Consignador buscarConsignador(String rut) throws PersistenciaException {
        return dao.obtenerConsignadores().stream()
                .filter(c -> c.getRut().equals(rut))
                .findFirst()
                .orElse(null);
    }

    public void guardarConsignador(Consignador consignador) throws PersistenciaException {
        if (consignador == null) {
            throw new PersistenciaException("Consignador no informado.");
        }
        if (buscarConsignador(consignador.getRut()) != null) {
            dao.actualizarConsignador(consignador);
            discos.stream()
                    .filter(d -> d.getConsignador().getRut().equals(consignador.getRut()))
                    .forEach(d -> d.setConsignador(consignador));
        } else {
            dao.insertarConsignador(consignador);
        }
    }



    public int cantidadDeDiscos(String rutConsignador) {
        return (int) discos.stream()
                .filter(d -> d.getConsignador().getRut().equals(rutConsignador))
                .count();
    }



}
