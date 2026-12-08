package cl.duoc.reMusic.model;

public class CdEstandar extends cl.duoc.reMusic.model.Disco {
    public static final String TIPO = "CD estandar";
    private static final double COSTO_BASE = 6000;

    private int cantidadPistas;
    private boolean caratulaOriginal;

    public CdEstandar(String codigo, String titulo, String artista, int anioEdicion, String condicion, int cantidadPistas, boolean caratulaOriginal) {
        super(codigo, titulo, artista, anioEdicion, condicion);
        this.cantidadPistas = cantidadPistas;
        this.caratulaOriginal = caratulaOriginal;
    }

    public int getCantidadPistas() {return cantidadPistas;}

    public void setCantidadPistas(int cantidadPistas) {
        if (cantidadPistas < 1 || cantidadPistas > 30){
            throw new IllegalArgumentException("La cantidad de pistas debe ser de 1 a 30");
        }
            this.cantidadPistas = cantidadPistas;
    }

    public boolean getCaratulaOriginal() {return caratulaOriginal;}

    public void setCaratulaOriginal(boolean caratulaOriginal) {
        this.caratulaOriginal = caratulaOriginal;
    }

    @Override
    public String getTipo() {return TIPO;}

    @Override
    public double calcularPrecio() {
        double subtotal = 6000;
        if (caratulaOriginal) {
            subtotal += 2000;
        }
        return aplicarCondicion(subtotal);
    }

}
