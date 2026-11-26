package com.mercado.dao;

import com.mercado.model.Producto;
import com.mercado.model.Proveedor;
import com.mercado.util.HibernateUtil;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Root;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.List;

public class ProveedorDAO implements IProveedorDAO {

    @Override
    public void guardar(Proveedor proveedor) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            // persist(): Asocia la nueva entidad a la sesión e inserta el registro en 'proveedores'
            session.persist(proveedor);
            tx.commit();
            System.out.println(">>> [DAO Hibernate] Proveedor persistido exitosamente con ID: " + proveedor.getId());
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            System.err.println(">>> [DAO Hibernate] Error al guardar proveedor: " + e.getMessage());
            throw new RuntimeException("Error al guardar proveedor con Hibernate", e);
        }
    }

    @Override
    public void actualizar(Proveedor proveedor) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            // merge(): Sincroniza el proveedor desasociado y ejecuta el UPDATE correspondiente
            session.merge(proveedor);
            tx.commit();
            System.out.println(">>> [DAO Hibernate] Proveedor actualizado: ID " + proveedor.getId());
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            System.err.println(">>> [DAO Hibernate] Error al actualizar proveedor: " + e.getMessage());
            throw new RuntimeException("Error al actualizar proveedor con Hibernate", e);
        }
    }

    @Override
    public void eliminar(Long id) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Proveedor proveedor = session.get(Proveedor.class, id);
            if (proveedor != null) {
                // remove(): Elimina el proveedor; Hibernate también limpia los registros asociados en 'productos_proveedores'
                session.remove(proveedor);
                System.out.println(">>> [DAO Hibernate] Proveedor eliminado: ID " + id);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            System.err.println(">>> [DAO Hibernate] Error al eliminar proveedor: " + e.getMessage());
            throw new RuntimeException("Error al eliminar proveedor con Hibernate", e);
        }
    }

    @Override
    public Proveedor buscarPorId(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // get(): Consulta directa por Clave Primaria (método nativo, no requiere Criteria)
            return session.get(Proveedor.class, id);
        } catch (Exception e) {
            System.err.println(">>> [DAO Hibernate] Error al buscar proveedor por ID: " + e.getMessage());
            return null;
        }
    }

    /**
     * Búsqueda por NIT implementada con JPA Criteria API (100% código Java sin cadenas HQL).
     */
    @Override
    public Proveedor buscarPorNit(String nit) {
        if (nit == null || nit.isBlank()) return null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // 1. Obtener el constructor de criterios (CriteriaBuilder)
            CriteriaBuilder cb = session.getCriteriaBuilder();

            // 2. Crear la consulta tipada para la clase Proveedor
            CriteriaQuery<Proveedor> cq = cb.createQuery(Proveedor.class);

            // 3. Definir la raíz de la consulta (FROM Proveedor)
            Root<Proveedor> root = cq.from(Proveedor.class);

            // 4. Construir la cláusula WHERE pr.nit = :nit usando cb.equal(...)
            cq.select(root).where(cb.equal(root.get("nit"), nit.trim()));

            // 5. Ejecutar la consulta tipada
            return session.createQuery(cq).uniqueResult();
        } catch (Exception e) {
            System.err.println(">>> [DAO Criteria API] Error al buscar por NIT: " + e.getMessage());
            return null;
        }
    }

    /**
     * Listado ordenado alfabéticamente implementado con JPA Criteria API.
     */
    @Override
    public List<Proveedor> listarTodos() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // 1. CriteriaBuilder para construir elementos de la consulta
            CriteriaBuilder cb = session.getCriteriaBuilder();

            // 2. CriteriaQuery tipado para Proveedor
            CriteriaQuery<Proveedor> cq = cb.createQuery(Proveedor.class);

            // 3. FROM Proveedor
            Root<Proveedor> root = cq.from(Proveedor.class);

            // 4. SELECT * FROM Proveedor ORDER BY razonSocial ASC
            cq.select(root).orderBy(cb.asc(root.get("razonSocial")));

            // 5. Retornar la lista de entidades
            return session.createQuery(cq).getResultList();
        } catch (Exception e) {
            System.err.println(">>> [DAO Criteria API] Error al listar proveedores: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Conteo relacional Many-to-Many implementado con JPA Criteria API (COUNT + JOIN).
     */
    @Override
    public long contarProductosPorProveedor(Long proveedorId) {
        if (proveedorId == null) return 0L;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            CriteriaBuilder cb = session.getCriteriaBuilder();

            // Consulta tipada que devuelve un Long (conteo)
            CriteriaQuery<Long> cq = cb.createQuery(Long.class);

            // FROM Producto p
            Root<Producto> rootProducto = cq.from(Producto.class);

            // JOIN p.proveedores pr (Navegación de la relación @ManyToMany sin cadenas SQL)
            Join<Producto, Proveedor> joinProveedor = rootProducto.join("proveedores");

            // SELECT COUNT(p) WHERE pr.id = :proveedorId
            cq.select(cb.count(rootProducto))
              .where(cb.equal(joinProveedor.get("id"), proveedorId));

            Long count = session.createQuery(cq).getSingleResult();
            return count != null ? count : 0L;
        } catch (Exception e) {
            System.err.println(">>> [DAO Criteria API] Error al contar productos del proveedor: " + e.getMessage());
            return 0L;
        }
    }
}