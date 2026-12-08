package cl.duoc.reMusic.model;

public class BoxSet extends Disco implements Coleccionable {

    public static final String TIPO = "Box set";
    private static final String PREFIJO = "BX";
    private static final double COSTO_BASE = 20000;
    private static final double COSTO_POR_CD = 5000;
    private static final double PORCENTAJE_COLECCION = 0.20;
    private static final double PORCENTAJE_NUMERADO = 0.30;

    private int cantidadCds;
    private boolean numerado;
    private boolean coleccionable;

    public BoxSet(String codigo, String titulo, String artista, int anioEdicion, String condicion, String estado, Consignador consignador, int cantidadCds, boolean numerado, boolean coleccionable) {
        super(codigo, titulo, artista, anioEdicion, condicion, estado, consignador);
        setCantidadCds(cantidadCds);
        setNumerado(numerado);
        setColeccionable(coleccionable);
    }


    public int getCantidadCds() { return cantidadCds; }

    public void setCantidadCds(int cantidadCds) {
        if (cantidadCds < 3 || cantidadCds > 12) {
            throw new IllegalArgumentException("La cantidad de CDs debe ser de 3 a 12.");
        }
        this.cantidadCds = cantidadCds;
    }

    public boolean isNumerado() { return numerado; }

    public void setNumerado(boolean numerado) { this.numerado = numerado; }

    public boolean isColeccionable() {
        return coleccionable;
    }

    @Override
    public void setColeccionable(boolean coleccionable) {
        this.coleccionable = coleccionable;
    }

    @Override
    public String getTipo() { return TIPO; }

    @Override
    public String getPrefijo() { return PREFIJO; }

    private double calcularSubtotal() {
        return COSTO_BASE + COSTO_POR_CD * cantidadCds;
    }

    @Override
    public double calcularRecargoColeccion() {
        double porcentaje = numerado ? PORCENTAJE_NUMERADO : PORCENTAJE_COLECCION;
        return calcularSubtotal() * porcentaje;
    }

    @Override
    public double calcularPrecio() {
        return aplicarCondicion(calcularSubtotal() + calcularRecargoColeccion());
    }
}
