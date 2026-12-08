package cl.duoc.reMusic.model;

public class EdicionEspecial extends cl.duoc.reMusic.model.Disco implements cl.duoc.reMusic.model.Coleccionable {
    public static final String TIPO = "Edicion Especial";
    private static final double COSTO_BASE = 10000;
    private static final double RECARGO = 0.1;

    private int cantidadCds;
    private boolean incluyeLibreto;
    private boolean coleccionable;

    public EdicionEspecial(String codigo, String titulo, String artista, int anioEdicion, String condicion, int cantidadCds, boolean incluyeLibreto, boolean coleccionable) {
        super(codigo, titulo, artista, anioEdicion, condicion);
        this.cantidadCds = cantidadCds;
        this.incluyeLibreto = incluyeLibreto;
        this.coleccionable = coleccionable;
    }

    public int getCantidadCds() {
        return cantidadCds;
    }

    public void setCantidadCds(int cantidadCds) {
        if (cantidadCds < 3 || cantidadCds > 4) {
            throw new IllegalArgumentException("La cantidad de cds debe de ser entre 3 y 4");
        }
        this.cantidadCds = cantidadCds;
    }

    public boolean isIncluyeLibreto() {
        return incluyeLibreto;
    }

    public void setIncluyeLibreto(boolean incluyeLibreto) {
        this.incluyeLibreto = incluyeLibreto;
    }

    @Override
    public boolean isColeccionable() {
        return coleccionable;
    }

    @Override
    public void setColeccionable(boolean coleccionable) {
        this.coleccionable = coleccionable;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    private double calcularSubtotal() {
        double subtotal = COSTO_BASE + 4000 * cantidadCds;
        if (incluyeLibreto) {
            subtotal += 3000;
        }
        return subtotal;
    }

    @Override
    public double calcularRecargoColeccion() {
        return calcularSubtotal() * RECARGO;
    }

    @Override
    public double calcularPrecio() {
        double total = calcularSubtotal() + calcularRecargoColeccion();
        return aplicarCondicion(total);
    }
}
