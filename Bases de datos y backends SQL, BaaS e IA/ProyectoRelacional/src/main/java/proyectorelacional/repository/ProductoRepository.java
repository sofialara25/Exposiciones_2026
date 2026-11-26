package proyectorelacional.repository;

import proyectorelacional.config.Conexion;
import proyectorelacional.exception.DataException;
import proyectorelacional.modelo.Producto;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductoRepository {

    public List<Producto> findAll() {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, precio, stock, categoria, estado FROM productos";

        try (Connection con = Conexion.getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Producto p = new Producto(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getDouble("precio"),
                        rs.getInt("stock"),
                        rs.getString("categoria"),
                        rs.getString("estado")
                );
                lista.add(p);
            }
        } catch (SQLException e) {
            throw new DataException("Error al consultar los productos en la base de datos", e);
        }
        return lista;
    }

    public List<Producto> filtrar(String busqueda, String categoriaFiltro) {
        List<Producto> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT id, nombre, precio, stock, categoria, estado FROM productos WHERE 1=1");

        boolean tieneBusqueda = (busqueda != null && !busqueda.trim().isEmpty());
        boolean tieneCategoria = (categoriaFiltro != null && !categoriaFiltro.trim().isEmpty());

        if (tieneBusqueda) {
            sql.append(" AND LOWER(nombre) LIKE LOWER(?)");
        }
        if (tieneCategoria) {
            sql.append(" AND LOWER(categoria) LIKE LOWER(?)");
        }

        try (Connection con = Conexion.getConnection(); PreparedStatement ps = con.prepareStatement(sql.toString())) {

            int index = 1;
            if (tieneBusqueda) {
                ps.setString(index++, "%" + busqueda.trim() + "%");
            }
            if (tieneCategoria) {
                ps.setString(index++, "%" + categoriaFiltro.trim() + "%");
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Producto p = new Producto(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getDouble("precio"),
                            rs.getInt("stock"),
                            rs.getString("categoria"),
                            rs.getString("estado")
                    );
                    lista.add(p);
                }
            }
        } catch (SQLException e) {
            throw new DataException("Error al filtrar los productos en la base de datos", e);
        }
        return lista;
    }

    public void save(Producto producto) {
        String sql = "INSERT INTO productos (nombre, precio, stock, categoria, estado) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = Conexion.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, producto.getNombre());
            ps.setDouble(2, producto.getPrecio());
            ps.setInt(3, producto.getStock());
            ps.setString(4, producto.getCategoria());
            ps.setString(5, producto.getEstado());

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("Error al insertar el producto en la base de datos", e);
        }
    }

    public void update(Producto producto) {
        String sql = "UPDATE productos SET nombre = ?, precio = ?, stock = ?, categoria = ?, estado = ? WHERE id = ?";

        try (Connection con = Conexion.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, producto.getNombre());
            ps.setDouble(2, producto.getPrecio());
            ps.setInt(3, producto.getStock());
            ps.setString(4, producto.getCategoria());
            ps.setString(5, producto.getEstado());
            ps.setInt(6, producto.getId());

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("Error al actualizar el producto con ID: " + producto.getId(), e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM productos WHERE id = ?";

        try (Connection con = Conexion.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("Error al eliminar el producto con ID: " + id, e);
        }
    }

    public boolean existeNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return false;
        }

        String sql = "SELECT COUNT(*) FROM productos WHERE LOWER(nombre) = LOWER(?)";
        try (Connection con = Conexion.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nombre.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            throw new DataException("Error al verificar duplicados en la base de datos", e);
        }
        return false;
    }

    public List<Producto> obtenerProductosAscendente() {
        List<Producto> lista = new ArrayList<>();

        String sql = "SELECT id, nombre, precio, stock, categoria, estado FROM productos ORDER BY nombre ASC";

        try (Connection con = Conexion.getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Producto p = new Producto(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getDouble("precio"),
                        rs.getInt("stock"),
                        rs.getString("categoria"),
                        rs.getString("estado")
                );
                lista.add(p);
            }
        } catch (SQLException e) {
            throw new DataException("Error al consultar productos", e);
        }
        return lista;
    }
}
