const express = require('express');
const app = express();
const PORT = 3000;

let productos = [
    {id: 1, nombre: 'cuaderno', precio: 5.000},
    {id: 2, nombre: 'Lapiz', precio: 700}
];

app.use(express.json());
app.get('/', (req, res) =>{
    res.send('Servidor de producto funcional');
});

app.get('/productos' , (req, res) => {
    res.json(productos);
});

//POST
app.post('/productos' , (req, res) => {
    const nuevoProducto = req.body;
    productos.push(nuevoProducto);
    res.status(201).json(nuevoProducto);
});

//PUT

app.put('/productos/:id', (req, res) => {
    const id = Number(req.params.id);
    const indice = productos.findIndex(producto => producto.id === id);

    if(indice === -1){
        return res.status(404).json({error: 'Producto no encontrado'});
    }
    productos[indice] =={
        ...productos[indice],
        ...res.dody,
        id
    };
    res.json(productos[indice]);
});

app.delete('/productos/:id' , (req , res) => {
    const id = Number(req. params.id);
    const indice = productos.findIndex(producto => producto.id === id);

    if(indice === -1){
        return res.status(404).json({error: 'Producto no encontrado'});
    }

    const productoEliminado = productos.splice(indice, 1) [0];
    res.json({message: 'Producto eliminado', producto: productoEliminado});
});

app.listen(PORT, () => {
    console.log(`Servidor escuchando en el puerto http://localhost:${PORT}`);
});