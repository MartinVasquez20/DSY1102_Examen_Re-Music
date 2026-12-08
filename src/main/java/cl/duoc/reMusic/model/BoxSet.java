package cl.duoc.reMusic.model;

public class BoxSet extends cl.duoc.reMusic.model.Disco implements cl.duoc.reMusic.model.Coleccionable {

    public static final String TIPO = "Box Set";
    private static final double COSTO_BASE = 20000;
    private static final double COLECCION = 0.2;
    private static final double COLECCION_NUMERADO = 0.3;


    private int cantidadCds;
    private boolean numerado;
    private boolean coleccionable;

    public BoxSet(String codigo, String titulo, String artista, int anioEdicion, String condicion, int cantidadCds, boolean numerado, boolean coleccionable) {
        super(codigo, titulo, artista, anioEdicion, condicion);
        this.cantidadCds = cantidadCds;
        this.numerado = numerado;
        this.coleccionable = coleccionable;
    }

    public int getCantidadCds() {return cantidadCds;}

    public void setCantidadCds(int cantidadCds) {
        if (cantidadCds < 3 || cantidadCds > 12){
            throw new IllegalArgumentException("La cantidad de cds debe de ser entre 3 y 12");
        }
        this.cantidadCds = cantidadCds;
    }

    public boolean isNumerado() {return numerado;}

    public void setNumerado(boolean numerado) {this.numerado = numerado;}

    @Override
    public boolean isColeccionable() {return coleccionable;}

    @Override
    public void setColeccionable(boolean coleccionable) {this.coleccionable = coleccionable;}

    @Override
    public String getTipo() {return TIPO;}

    private double calcularSubtotal() {
        return COSTO_BASE + 5000 * cantidadCds;
    }

    @Override
    public double calcularRecargoColeccion() {
        double porcentaje = numerado ? COLECCION_NUMERADO : COLECCION;
        return calcularSubtotal() * porcentaje;
    }
    @Override
    public double calcularPrecio() {
        double total = calcularSubtotal() + calcularRecargoColeccion();
        return aplicarCondicion(total);
    }
}
