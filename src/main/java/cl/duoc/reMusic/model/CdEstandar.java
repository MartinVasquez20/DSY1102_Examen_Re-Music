package cl.duoc.reMusic.model;

public class CdEstandar extends Disco {

    public static final String TIPO = "CD estándar";
    private static final String PREFIJO = "CD";
    private static final double COSTO_BASE = 6000;
    private static final double EXTRA_CARATULA = 2000;

    private int cantidadPistas;
    private boolean caratulaOriginal;

    public CdEstandar(String codigo, String titulo, String artista, int anioEdicion,
                      String condicion, String estado, Consignador consignador,
                      int cantidadPistas, boolean caratulaOriginal) {
        super(codigo, titulo, artista, anioEdicion, condicion, estado, consignador);
        setCantidadPistas(cantidadPistas);
        setCaratulaOriginal(caratulaOriginal);
    }

    public int getCantidadPistas() { return cantidadPistas; }

    public void setCantidadPistas(int cantidadPistas) {
        if (cantidadPistas < 1 || cantidadPistas > 30) {
            throw new IllegalArgumentException("La cantidad de pistas debe ser de 1 a 30.");
        }
        this.cantidadPistas = cantidadPistas;
    }

    public boolean isCaratulaOriginal() { return caratulaOriginal; }

    public void setCaratulaOriginal(boolean caratulaOriginal) {
        this.caratulaOriginal = caratulaOriginal;
    }

    @Override
    public String getTipo() { return TIPO; }

    @Override
    public String getPrefijo() { return PREFIJO; }

    @Override
    public double calcularPrecio() {
        double subtotal = COSTO_BASE;
        if (caratulaOriginal) {
            subtotal += EXTRA_CARATULA;
        }
        return aplicarCondicion(subtotal);
    }
}