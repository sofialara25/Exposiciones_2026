import { useState } from 'react';

// Componente del formulario para crear o editar un producto
function Formulario({ onGuardar }) {
  const [nombre, setNombre] = useState('');
  const [precio, setPrecio] = useState('');
  const [cantidad, setCantidad] = useState('');

  const enviarFormulario = (e) => {
    e.preventDefault(); // Evita que la página se recargue

    // Enviamos el producto al componente padre (App)
    onGuardar({
      nombre: nombre,
      precio: Number(precio),
      cantidad: Number(cantidad),
    });

    // Limpiamos las cajas de texto
    setNombre('');
    setPrecio('');
    setCantidad('');
  };

  return (
    <form className="caja formulario" onSubmit={enviarFormulario}>
      <h2>➕ Nuevo Producto</h2>

      <input
        type="text"
        placeholder="Nombre del producto"
        value={nombre}
        onChange={(e) => setNombre(e.target.value)}
        required
      />

      <input
        type="number"
        placeholder="Precio ($)"
        value={precio}
        onChange={(e) => setPrecio(e.target.value)}
        required
      />

      <input
        type="number"
        placeholder="Cantidad"
        value={cantidad}
        onChange={(e) => setCantidad(e.target.value)}
        required
      />

      <button type="submit" className="btn-guardar">Guardar</button>
    </form>
  );
}

export default Formulario;