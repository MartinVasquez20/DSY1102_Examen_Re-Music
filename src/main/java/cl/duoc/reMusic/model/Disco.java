package cl.duoc.reMusic.model;

public abstract class Disco {

    public static final String[] CONDICIONES = {"Como nuevo", "Muy bueno", "Bueno", "Regular"};
    public static final String[] ESTADOS = {"Recibido", "En revisión", "A la venta", "Vendido"};

    private static final int DISCOS_PARA_DESCUENTO = 3;
    private static final double FACTOR_DESCUENTO = 0.90;

    private String codigo;
    private String titulo;
    private String artista;
    private int anioEdicion;
    private String condicion;
    private String estado;
    private Consignador consignador;

    public Disco(String codigo, String titulo, String artista, int anioEdicion,
                 String condicion, String estado, Consignador consignador) {
        setCodigo(codigo);
        setTitulo(titulo);
        setArtista(artista);
        setAnioEdicion(anioEdicion);
        setCondicion(condicion);
        setEstado(estado);
        setConsignador(consignador);
    }

    public String getCodigo() { return codigo; }

    private void setCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código no puede estar vacío.");
        }
        String limpio = codigo.trim().toUpperCase();
        if (!limpio.matches(getPrefijo() + "-[0-9]{5}")) {
            throw new IllegalArgumentException("El código de un " + getTipo()
                    + " debe tener el formato " + getPrefijo() + "-00000.");
        }
        this.codigo = limpio;
    }

    public String getTitulo() { return titulo; }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("El título no puede estar vacío.");
        }
        this.titulo = titulo.trim();
    }

    public String getArtista() { return artista; }

    public void setArtista(String artista) {
        if (artista == null || artista.trim().isEmpty()) {
            throw new IllegalArgumentException("El artista no puede estar vacío.");
        }
        this.artista = artista.trim();
    }

    public int getAnioEdicion() { return anioEdicion; }

    public void setAnioEdicion(int anioEdicion) {
        int anioActual = java.time.Year.now().getValue();
        if (anioEdicion < 1982 || anioEdicion > anioActual) {
            throw new IllegalArgumentException("El año de edición debe estar entre 1982 y " + anioActual + ".");
        }
        this.anioEdicion = anioEdicion;
    }   

    public String getCondicion() { return condicion; }

    public void setCondicion(String condicion) {
        if (!estaEnLista(condicion, CONDICIONES)) {
            throw new IllegalArgumentException("Seleccione la condición física del disco.");
        }
        this.condicion = condicion;
    }

    public String getEstado() { return estado; }

    public void setEstado(String estado) {
        if (!estaEnLista(estado, ESTADOS)) {
            throw new IllegalArgumentException("Seleccione el estado del disco.");
        }
        this.estado = estado;
    }

    public Consignador getConsignador() { return consignador; }

    public void setConsignador(Consignador consignador) {
        if (consignador == null) {
            throw new IllegalArgumentException("Seleccione o registre el consignador del disco.");
        }
        this.consignador = consignador;
    }

    private boolean estaEnLista(String valor, String[] opciones) {
        for (String opcion : opciones) {
            if (opcion.equals(valor)) {
                return true;
            }
        }
        return false;
    }

    private double obtenerFactorCondicion() {
        if (condicion.equals("Como nuevo")) {
            return 1.0;
        } else if (condicion.equals("Muy bueno")) {
            return 0.9;
        } else if (condicion.equals("Bueno")) {
            return 0.75;
        } else {
            return 0.5;
        }
    }

    protected double aplicarCondicion(double precio) {
        return precio * obtenerFactorCondicion();
    }

    public abstract double calcularPrecio();

    public double calcularPrecio(int discosDelConsignador) {
        double precio = calcularPrecio();
        if (discosDelConsignador >= DISCOS_PARA_DESCUENTO) {
            precio = precio * FACTOR_DESCUENTO;
        }
        return precio;
    }

    public abstract String getTipo();
    public abstract String getPrefijo();
}
