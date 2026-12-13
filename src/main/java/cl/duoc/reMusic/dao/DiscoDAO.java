package cl.duoc.reMusic.dao;

import cl.duoc.reMusic.model.Consignador;
import cl.duoc.reMusic.model.Disco;

import java.util.List;

public interface DiscoDAO {

    List<Disco> obtenerTodos() throws PersistenciaException;

    void insertar(Disco disco) throws PersistenciaException;
    void actualizar(Disco disco) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;

    List<Consignador> obtenerConsignadores() throws PersistenciaException;

    void insertarConsignador(Consignador consignador) throws PersistenciaException;

    void actualizarConsignador(Consignador consignador) throws PersistenciaException;
}
