package com.mercado.dao;

import com.mercado.model.Producto;
import com.mercado.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.ArrayList;
import java.util.List;

public class ProductoDAO implements IProductoDAO {

    @Override
    public void guardar(Producto producto) {
        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            session.persist(producto);
            tx.commit();
            System.out.println(">>> [DAO Hibernate] Producto persistido exitosamente con ID: " + producto.getId());
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            System.err.println(">>> [DAO Hibernate] Error al guardar producto: " + e.getMessage());
            throw new RuntimeException("Error al guardar producto con hibernate", e);
        }
    }

    @Override
    public void actualizar(Producto producto) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            session.merge(producto);

            tx.commit();
            System.out.println(">>> [DAO Hibernate] Producto actualizado: ID" + producto.getId());
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            System.err.println(">>> [DAO Hibernate] Error al actualizar producto: " + e.getMessage());
            throw new RuntimeException("Error al actualizar producto con Hibernate", e);
        }
    }

    @Override
    public void eliminar(Long Id) {
        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            Producto producto = session.get(Producto.class, Id);

            if (producto != null) {
                session.remove(producto);
                System.out.println(">>> [DAO Hibernate] Producto eliminado: ID" + Id);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            System.out.println(">>> [DAO Hibernate] Error al eliminar producto: " + e.getMessage());
            throw new RuntimeException("Error al eliminar producto con Hibernate", e);
        }
    }

    @Override
    public Producto buscarPorId(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Producto.class, id);
        } catch (Exception e) {
            System.err.println(">>> [DAO Hibernate] Error al buscar producto por ID: " + e.getMessage());
            return null;
        }
    }

    @Override
    public Producto buscarPorCodigo(String codigo) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            String hql = "FROM Producto p WHERE p.codigo = :codigo";
            Query<Producto> query = session.createQuery(hql, Producto.class);
            query.setParameter("codigo", codigo);

            return query.uniqueResult();
        } catch (Exception e) {
            System.err.println(">>> [DAO Hibernate] Error al buscar por código: " + e.getMessage());
            return null;
        }
    }

    @Override
    public List<Producto> listarTodos() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT DISTINCT p FROM Producto p ORDER BY p.id DESC";
            Query<Producto> query = session.createQuery(hql, Producto.class);
            return query.list();
        } catch (Exception e) {
            System.err.println(">>> [DAO Hibernate] Error al listar productos: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public List<Producto> buscarPorNombre(String termino) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT DISTINCT p FROM Producto p WHERE lower(p.nombre) LIKE :termino OR lower(p.descripcion) LIKE :termino ORDER BY p.nombre ASC";
            Query<Producto> query = session.createQuery(hql, Producto.class);
            query.setParameter("termino", "%" + termino.toLowerCase().trim() + "%");
            return query.list();
        } catch (Exception e) {
            System.err.println(">>> [DAO Hibernate] Error al buscar por nombre: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public List<Producto> filtrarPorCategoria(String categoria) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT DISTINCT p FROM Producto p WHERE (p.categoria.nombre = :categoria OR p.categoria.codigo = :categoria) ORDER BY p.nombre ASC";
            Query<Producto> query = session.createQuery(hql, Producto.class);
            query.setParameter("categoria", categoria);
            return query.list();
        } catch (Exception e) {
            System.err.println(">>> [DAO Hibernate] Error al filtrar por categoría: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public List<Producto> filtrarAvanzado(String nombre, String categoria, Double minPrecio, Double maxPrecio, Boolean soloEnStock) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}