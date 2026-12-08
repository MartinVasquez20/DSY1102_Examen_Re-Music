package cl.duoc.reMusic.model;

public class EdicionEspecial extends Disco implements Coleccionable {

    public static final String TIPO = "Edición especial";
    private static final String PREFIJO = "ED";
    private static final double COSTO_BASE = 10000;
    private static final double COSTO_POR_CD = 4000;
    private static final double EXTRA_LIBRETO = 3000;
    private static final double PORCENTAJE_COLECCION = 0.10;

    private int cantidadCds;
    private boolean incluyeLibreto;
    private boolean coleccionable;

    public EdicionEspecial(String codigo, String titulo, String artista, int anioEdicion, String condicion, String estado, Consignador consignador, int cantidadCds, boolean incluyeLibreto, boolean coleccionable) {
        super(codigo, titulo, artista, anioEdicion, condicion, estado, consignador);
        setCantidadCds(cantidadCds);
        setIncluyeLibreto(incluyeLibreto);
        setColeccionable(coleccionable);
    }


    public int getCantidadCds() { return cantidadCds; }

    public void setCantidadCds(int cantidadCds) {
        if (cantidadCds < 3 || cantidadCds > 4) {
            throw new IllegalArgumentException("La cantidad de CDs debe ser de 3 a 4.");
        }
        this.cantidadCds = cantidadCds;
    }

    public boolean isIncluyeLibreto() { return incluyeLibreto; }

    public void setIncluyeLibreto(boolean incluyeLibreto) {
        this.incluyeLibreto = incluyeLibreto;
    }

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
        double subtotal = COSTO_BASE + COSTO_POR_CD * cantidadCds;
        if (incluyeLibreto) {
            subtotal += EXTRA_LIBRETO;
        }
        return subtotal;
    }


    @Override
    public double calcularRecargoColeccion() {
        return calcularSubtotal() * PORCENTAJE_COLECCION;
    }

    @Override
    public double calcularPrecio() {
        return aplicarCondicion(calcularSubtotal() + calcularRecargoColeccion());
    }
}