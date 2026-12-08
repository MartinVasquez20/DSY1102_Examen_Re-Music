package cl.duoc.reMusic.model;


public abstract class Disco {
    private String codigo;
    private String titulo;
    private String artista;
    private int anioEdicion;
    private String condicion;

    private double getFactorCondicion() {
        switch (condicion) {
            case "Como nuevo": return 1.00;
            case "Muy bueno":  return 0.90;
            case "Bueno":      return 0.75;
            default:           return 0.50;
        }
    }

    public Disco(String codigo, String titulo, String artista, int anioEdicion, String condicion) {
        this.codigo = codigo;
        this.titulo = titulo;
        this.artista = artista;
        this.anioEdicion = anioEdicion;
        this.condicion = condicion;
    }

    public String getCodigo() {return codigo;}

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()){
            throw new IllegalArgumentException("El codigo no puede estar vacio");
        }
        this.codigo = codigo.trim();
    }

    public String getTitulo() {return titulo;}

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()){
            throw new IllegalArgumentException("El titulo no puede estar vacio");
        }
            this.titulo = titulo.trim();
    }

    public String getArtista() {return artista;}

    public void setArtista(String artista) {
       if (artista == null || artista.isBlank()){
           throw new IllegalArgumentException("El artista no puede estar vacio");
       }
            this.artista = artista.trim();
    }

    public int getAnioEdicion() {return anioEdicion;}

    public void setAnioEdicion(int anioEdicion) {
       if (anioEdicion < 1982 || anioEdicion > 2026){
           throw new IllegalArgumentException("El año de la edicion debe estar entre 1982 y 2026");
       }
            this.anioEdicion = anioEdicion;
    }

    public String getCondicion() {return condicion;}

    public void setCondicion(String condicion) {
        if (condicion == null ) {
            throw new IllegalArgumentException(
                    "La condición física debe ser: Como nuevo, Muy bueno, Bueno o Regular.");
        }
        this.condicion = condicion;
    }

    double aplicarCondicion(double precio) {
        return precio * getFactorCondicion();
    }

    public abstract String getTipo();


    public abstract double calcularPrecio();
}
