import { useState, useEffect } from 'react';
import Contador from './Components/Contador.jsx';
import Formulario from './Components/Formulario.jsx';
import Tarjetas from './Components/Tarjetas.jsx';
import './App.css';

const API_URL = 'http://localhost:8080/productos';

function App() {
  const[productos, setProductos] = useState([])
  const[modoOscuro, setModoOscuro] = useState(false);

  const cargarProductos = async () => {
    try {
      const respuesta = await fetch(API_URL);
      const datos = await respuesta.json();
      if(Array.isArray(datos)){
        setProductos(datos);
      }
    }catch(error){
      console.error('Error al cargar los productos', error)
    }
  };

  //POST
  const agregarProducto = async (nuevo) =>{
    await fetch (API_URL,{
      method: 'POST',
      headers: {'Content-Type': 'application/json'},
      body: JSON.stringify(nuevo),
    });
    cargarProductos();
  }

  const eliminarProducto = async(id) =>{
    await fetch(`${API_URL}/${id}`, {method: 'DELETE'});
    cargarProductos();
  };

  useEffect(() => {
    cargarProductos();
    const intervalo = setInterval(cargarProductos, 1500);
    return () => clearInterval(intervalo);
  }, []);

  return (
    <div className={modoOscuro ? 'contenedor oscuro' : 'contenedor'}>
      <header className="encabezado">
        <h1>📦 Mini CRUD de Productos con React</h1>
        <button onClick={() => setModoOscuro(!modoOscuro)}>
          {modoOscuro ? '☀️ Modo Claro' : '🌙 Modo Oscuro'}
        </button>
      </header>

      {/* Ejemplo simple de estado local (useState) */}
      <Contador />

      {/* Comunicación Padre <-> Hijos mediante Props */}
      <div className="layout">
        <Formulario onGuardar={agregarProducto} />
        <Tarjetas productos={productos} onEliminar={eliminarProducto} />
      </div>
    </div>
  );
}
  export default App;
