package cl.duoc.reMusic.repository;

import cl.duoc.reMusic.dao.DiscoDAO;
import cl.duoc.reMusic.dao.PersistenciaException;
import cl.duoc.reMusic.model.Disco;
import cl.duoc.reMusic.model.Consignador;

import java.util.ArrayList;
import java.util.List;

public class DiscoRepository {

    private final DiscoDAO dao;
    private final List<Disco> discos = new ArrayList<>();
    private final List<Consignador> consignadores = new ArrayList<>();

    public DiscoRepository(DiscoDAO dao) {
        this.dao = dao;
    }

    public void cargar() throws PersistenciaException {
        List<Disco> discosLeidos = dao.obtenerTodos();
        List<Consignador> consignadoresLeidos = dao.obtenerConsignadores();
        discos.clear();
        discos.addAll(discosLeidos);
        consignadores.clear();
        consignadores.addAll(consignadoresLeidos);
    }

    public List<Disco> listar(){return List.copyOf(discos);}

    public List<Consignador> listarConsignadores(){return List.copyOf(consignadores);}

    public List<Disco> buscar(String texto, String tipo){
        String criterio =texto.trim().toLowerCase();
        List<Disco> resultado = new ArrayList<>();

        for(Disco disco : discos){

            boolean cumpleTipo = tipo.equals("Todos") ||disco.getTipo().equals(tipo);
            boolean cumpleTexto = criterio.isEmpty() ||disco.getCodigo().toLowerCase().contains(criterio)
                    ||disco.getConsignador().getRut().toLowerCase().contains(criterio) ||disco.getConsignador().getNombre().toLowerCase().contains(criterio);
            if(cumpleTipo && cumpleTexto){
                resultado.add(disco);
            }
        }
        return resultado;
    }

    public void registrar(Disco nuevo, boolean consignadorNuevo) throws PersistenciaException{

        for(Disco actual : discos){

            if(actual.getCodigo().equals(nuevo.getCodigo())){
                throw new IllegalArgumentException("Disco existente con ese codigo");
            }

        }
        if(consignadorNuevo){
            registrarConsignador(nuevo.getConsignador());
        }
        dao.insertar(nuevo);
        discos.add(nuevo);

    }

    public void actualizar(Disco editado, boolean consignadorNuevo) throws PersistenciaException{

        if(consignadorNuevo){
            registrarConsignador(editado.getConsignador());
        }
        dao.actualizar(editado);
        for (int i =0; i < discos.size(); i++){

            if(discos.get(i).getCodigo().equals(editado.getCodigo())){
                discos.set(i, editado);
            }
        }

    }

    public void eliminar(Disco seleccionado) throws PersistenciaException{
        dao.eliminar(seleccionado);
        discos.removeIf(d -> d.getCodigo().equals(seleccionado.getCodigo()));
    }

    public void registrarConsignador(Consignador nuevo) throws PersistenciaException{

        for (Consignador actual : consignadores){

            if(actual.getRut().equals(nuevo.getRut())){
                throw new IllegalArgumentException("Consignador existente con ese rut");
            }

        }
        dao.insertarConsignador(nuevo);
        consignadores.add(nuevo);

    }

    public int contarDiscos(Consignador consignador) {

        int cantidad=0;
        for(Disco disco : discos){
            if(disco.getConsignador().getRut().equals(consignador.getRut())){
                cantidad++;
            }
        }
        return cantidad;

    }

    public double calcularPrecioFinal(Disco disco) {
        return disco.calcularPrecio(contarDiscos(disco.getConsignador()));
    }

}
