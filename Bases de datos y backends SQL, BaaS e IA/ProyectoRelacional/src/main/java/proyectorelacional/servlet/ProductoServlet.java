package proyectorelacional.servlet;
import proyectorelacional.modelo.Producto;
import proyectorelacional.service.ProductoService;
import java.io.IOException;
import java.util.List;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

  @WebServlet(name = "ProductoServlet", urlPatterns = {"/productos"})
public class ProductoServlet extends HttpServlet {
    private ProductoService productoService;

  @Override
    public void init() throws ServletException {
        super.init();
        this.productoService = new ProductoService();
    }
    
@Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        try {
            String accion = request.getParameter("accion");
            
           
            if ("exportar".equals(accion)) {
                response.setContentType("application/vnd.ms-excel;charset=UTF-8");
                response.setHeader("Content-Disposition", "attachment; filename=productos.xls");
                
                List<Producto> lista = productoService.obtenerProductosAscendente();
                
                try (PrintWriter out = response.getWriter()) {
                    out.println("ID\tNombre\tCategoría\tPrecio\tStock\tEstado");
                    for (Producto p : lista) {
                        out.println(p.getId() + "\t" + 
                                    p.getNombre() + "\t" + 
                                    p.getCategoria() + "\t" + 
                                    p.getPrecio() + "\t" + 
                                    p.getStock() + "\t" + 
                                    p.getEstado());
                    }
                }
                return; 
            }
            
        
            String busqueda = request.getParameter("busqueda");
            String categoriaFiltro = request.getParameter("filtroCategoria");
            
            List<Producto> listaProductos;
            
            if ((busqueda != null && !busqueda.trim().isEmpty()) || (categoriaFiltro != null && !categoriaFiltro.trim().isEmpty())) {
                listaProductos = productoService.filtrarProductos(busqueda, categoriaFiltro);
            } else {
                listaProductos = productoService.obtenerProductos();
            }
            
            request.setAttribute("productos", listaProductos);
            request.getRequestDispatcher("productos.jsp").forward(request, response);
            
        } catch (Exception e) {
    e.printStackTrace();
    request.setAttribute("error", "Error al procesar la solicitud: " + e.getMessage());
    request.getRequestDispatcher("productos.jsp").forward(request, response);
}
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String accion = request.getParameter("accion");
            
            if ("actualizar".equals(accion)) {
                int id = Integer.parseInt(request.getParameter("id"));
                String nombre = request.getParameter("nombre");
                String categoria = request.getParameter("categoria");
                double precio = Double.parseDouble(request.getParameter("precio"));
                int stock = Integer.parseInt(request.getParameter("stock"));
                String estado = request.getParameter("estado");
                
                productoService.actualizarProducto(id, nombre, categoria, precio, stock, estado);
            } else {
                String nombre = request.getParameter("nombre");
                String categoria = request.getParameter("categoria");
                double precio = Double.parseDouble(request.getParameter("precio"));
                int stock = Integer.parseInt(request.getParameter("stock"));
                String estado = request.getParameter("estado");
                
                productoService.registrarProducto(nombre, categoria, precio, stock, estado);
            }
            
            response.sendRedirect("productos");
            
        } catch (Exception e) {
    e.printStackTrace();
    request.setAttribute("error", "Error al procesar la solicitud: " + e.getMessage());
    request.getRequestDispatcher("productos.jsp").forward(request, response);
}     
    }
}