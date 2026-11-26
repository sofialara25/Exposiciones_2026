import { useState } from 'react';

function Contador() {
    const {numero, setNumero} = useState(0);

    return(
        <div className='caja'>
            <span> Carrito Reactiv: <strong>{numero}</strong></span>
            <button onClick={()=>setNumero(numero +1)}>+1</button>
            <button onClick={()=>setNumero(numero -1)}>-1</button>
        </div>
    );
}
export default Contador;