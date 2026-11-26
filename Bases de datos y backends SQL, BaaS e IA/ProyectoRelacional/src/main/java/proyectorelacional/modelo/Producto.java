package proyectorelacional.modelo;

public class Producto {

    private int id;
    private String nombre;
    private double precio;
    private int stock;
    private String categoria;
    private String estado;

    public Producto() {
    }

    public Producto(String nombre, double precio, int stock, String categoria, String estado) {
        this.nombre = nombre;
        this.precio = precio;
        this.stock = stock;
        this.categoria = categoria;
        this.estado = estado;
    }

    public Producto(int id, String nombre, double precio, int stock, String categoria, String estado) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.stock = stock;
        this.categoria = categoria;
        this.estado = estado;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return "ID: " + id + " | Producto: " + nombre + " | Precio: $" + precio + " | Stock: " + stock + " | Categoria: " + categoria + " | Estado: " + estado;
    }
}
