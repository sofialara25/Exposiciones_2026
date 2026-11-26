package proyectorelacional.service;

import proyectorelacional.modelo.Producto;
import proyectorelacional.repository.ProductoRepository;
import java.util.List;

public class ProductoService {

    private final ProductoRepository productoRepository;

    public ProductoService() {
        this.productoRepository = new ProductoRepository();
    }

    public List<Producto> obtenerProductos() {
        return productoRepository.findAll();
    }

    public List<Producto> filtrarProductos(String busqueda, String categoria) {
        return productoRepository.filtrar(busqueda, categoria);
    }

    public void registrarProducto(String nombre, String categoria, double precio, int stock, String estado) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del producto no puede estar vacío.");
        }

        if (productoRepository.existeNombre(nombre)) {
            throw new IllegalArgumentException("Ya existe un producto registrado con el nombre: " + nombre);
        }

        if (precio < 0) {
            throw new IllegalArgumentException("El precio no puede ser un valor negativo.");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser un valor negativo.");
        }

        Producto producto = new Producto(nombre, precio, stock, categoria, estado);
        productoRepository.save(producto);
    }

    public void actualizarProducto(int id, String nombre, String categoria, double precio, int stock, String estado) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID de producto no válido.");
        }
        if (precio < 0 || stock < 0) {
            throw new IllegalArgumentException("El precio y el stock no pueden ser negativos.");
        }

        Producto producto = new Producto(id, nombre, precio, stock, categoria, estado);
        productoRepository.update(producto);
    }

    public void eliminarProducto(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID de producto no válido para eliminar.");
        }
        productoRepository.delete(id);
    }

    public List<Producto> obtenerProductosAscendente() {
        return productoRepository.obtenerProductosAscendente();
    }
}
