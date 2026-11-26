function Tarjetas({ productos, onEliminar }) {
  return (
    <div className="caja">
      <h2>📋 Productos ({productos.length})</h2>

      <div className="grid-tarjetas">
        {productos.map((prod) => (
          <div key={prod.id} className="tarjeta-producto">
            <small>ID #{prod.id}</small>
            <h3>{prod.nombre}</h3>
            <p className="precio">${prod.precio}</p>
            <p>Stock: {prod.cantidad} uds.</p>
            <button
              className="btn-eliminar"
              onClick={() => onEliminar(prod.id)}
            >
              🗑️ Eliminar
            </button>
          </div>
        ))}
      </div>
    </div>
  );
}

export default Tarjetas;