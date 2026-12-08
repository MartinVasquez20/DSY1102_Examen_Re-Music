package cl.duoc.reMusic.model;

public interface Coleccionable {
    boolean isColeccionable();

    void setColeccionable(boolean coleccionable);

    double calcularRecargoColeccion();
}
