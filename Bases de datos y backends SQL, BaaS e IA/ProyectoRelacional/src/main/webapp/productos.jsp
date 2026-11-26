<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Gestión de Productos</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    </head>
    <body class="bg-light">

        <nav class="navbar navbar-dark bg-dark mb-4">
            <div class="container">
                <a class="navbar-brand" href="productos">Gestión de Productos</a>
                <span class="navbar-text text-light">PostgreSQL</span>
            </div>
        </nav>

        <div class="container pb-5">

            <c:if test="${not empty error}">
                <div class="alert alert-danger">${error}</div>
            </c:if>

            <div class="row g-4">
                <!-- Formulario para registrar producto -->
                <div class="col-md-4">
                    <div class="card">
                        <div class="card-header fw-bold">Registrar Producto</div>
                        <div class="card-body">
                            <form action="productos" method="POST">
                                <div class="mb-3">
                                    <label class="form-label">Nombre</label>
                                    <input type="text" class="form-control" name="nombre" required placeholder="Ej. Teclado">
                                </div>

                                <div class="mb-3">
                                    <label class="form-label">Categoría</label>
                                    <input type="text" class="form-control" name="categoria" required placeholder="Ej. Tecnología">
                                </div>

                                <div class="mb-3">
                                    <label class="form-label">Precio</label>
                                    <input type="number" step="0.01" class="form-control" name="precio" required placeholder="0.00">
                                </div>

                                <div class="mb-3">
                                    <label class="form-label">Stock</label>
                                    <input type="number" class="form-control" name="stock" required placeholder="0">
                                </div>

                                <div class="mb-3">
                                    <label class="form-label">Estado</label>
                                    <select class="form-select" name="estado">
                                        <option value="Activo" selected>Activo</option>
                                        <option value="Inactivo">Inactivo</option>
                                    </select>
                                </div>

                                <button type="submit" class="btn btn-primary w-100">Guardar</button>
                            </form>
                        </div>
                    </div>
                </div>

                <!-- Filtros y tabla de productos -->
                <div class="col-md-8">
                    <div class="card mb-3">
                        <div class="card-body">
                            <form action="productos" method="GET" class="row g-2">
                                <div class="col-md-4">
                                    <input type="text" class="form-control" name="busqueda" placeholder="Buscar por nombre..." value="${param.busqueda}">
                                </div>
                                <div class="col-md-4">
                                    <input type="text" class="form-control" name="filtroCategoria" placeholder="Categoría..." value="${param.filtroCategoria}">
                                </div>
                                <div class="col-md-4 d-flex gap-1">
                                    <button type="submit" class="btn btn-dark">Buscar</button>
                                    <a href="productos" class="btn btn-outline-secondary">Limpiar</a>
                                    <a href="productos?accion=exportar" class="btn btn-success">Excel</a>
                                </div>
                            </form>
                        </div>
                    </div>

                    <div class="card">
                        <div class="card-header fw-bold">Lista de Productos</div>
                        <div class="card-body table-responsive">
                            <c:choose>
                                <c:when test="${not empty productos}">
                                    <table class="table table-bordered table-striped align-middle">
                                        <thead class="table-light">
                                            <tr>
                                                <th>ID</th>
                                                <th>Nombre</th>
                                                <th>Categoría</th>
                                                <th>Precio</th>
                                                <th>Stock</th>
                                                <th>Estado</th>
                                                <th>Acciones</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <c:forEach var="p" items="${productos}">
                                                <tr>
                                                    <td>${p.id}</td>
                                                    <td>${p.nombre}</td>
                                                    <td>${p.categoria}</td>
                                                    <td>$${p.precio}</td>
                                                    <td>${p.stock}</td>
                                                    <td>${p.estado}</td>
                                                    <td>
                                                        <details class="mb-1">
                                                            <summary class="btn btn-sm btn-warning">Editar</summary>
                                                            <form action="productos" method="POST" class="mt-2 p-2 border rounded bg-light">
                                                                <input type="hidden" name="accion" value="actualizar">
                                                                <input type="hidden" name="id" value="${p.id}">

                                                                <div class="mb-2">
                                                                    <input type="text" class="form-control form-control-sm" name="nombre" value="${p.nombre}" required>
                                                                </div>
                                                                <div class="mb-2">
                                                                    <input type="text" class="form-control form-control-sm" name="categoria" value="${p.categoria}" required>
                                                                </div>
                                                                <div class="mb-2">
                                                                    <input type="number" step="0.01" class="form-control form-control-sm" name="precio" value="${p.precio}" required>
                                                                </div>
                                                                <div class="mb-2">
                                                                    <input type="number" class="form-control form-control-sm" name="stock" value="${p.stock}" required>
                                                                </div>
                                                                <div class="mb-2">
                                                                    <select class="form-select form-select-sm" name="estado">
                                                                        <option value="Activo" ${p.estado == 'Activo' ? 'selected' : ''}>Activo</option>
                                                                        <option value="Inactivo" ${p.estado == 'Inactivo' ? 'selected' : ''}>Inactivo</option>
                                                                    </select>
                                                                </div>
                                                                <button type="submit" class="btn btn-sm btn-primary w-100">Actualizar</button>
                                                            </form>
                                                        </details>

                                                        <form action="productos" method="POST" onsubmit="return confirm('¿Eliminar este producto?');">
                                                            <input type="hidden" name="accion" value="eliminar">
                                                            <input type="hidden" name="id" value="${p.id}">
                                                            <button type="submit" class="btn btn-sm btn-danger w-100">Eliminar</button>
                                                        </form>
                                                    </td>
                                                </tr>
                                            </c:forEach>
                                        </tbody>
                                    </table>
                                </c:when>
                                <c:otherwise>
                                    <p class="text-muted mb-0 text-center">No hay productos registrados.</p>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </div>
            </div>

        </div>

    </body>
</html>