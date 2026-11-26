<script setup>
import { ref, computed, onMounted } from 'vue'

const pizzas = ref([])

const URL_API = 'http://localhost:3001/pizzas'

const errorApi = ref('')

const tamanos = [
  { valor: 'personal', etiqueta: 'Personal', porciones: '4 porciones' },
  { valor: 'mediana', etiqueta: 'Mediana', porciones: '6 porciones' },
  { valor: 'familiar', etiqueta: 'Familiar', porciones: '8 porciones' }
]

const tamanoElegido = ref('mediana')

const pedido = ref([])
let siguienteId = 1

const nuevoNombre = ref('')
const nuevosIngredientes = ref('')
const nuevoPersonal = ref(null)
const nuevoMediana = ref(null)
const nuevoFamiliar = ref(null)
const error = ref('')

const etapa = ref('pedido')
const clienteNombre = ref('')
const clienteDireccion = ref('')
const metodoPago = ref('efectivo')
const pagaCon = ref(null)
const errorPago = ref('')
const recibo = ref(null)

const metodos = [
  { valor: 'efectivo', etiqueta: 'Efectivo' },
  { valor: 'tarjeta', etiqueta: 'Tarjeta (datáfono)' },
  { valor: 'nequi', etiqueta: 'Nequi' }
]


const total = computed(() => {
  return pedido.value.reduce((suma, item) => suma + item.precio, 0)
})

const cantidad = computed(() => pedido.value.length)

const cambio = computed(() => (pagaCon.value || 0) - total.value)


function formatoPesos(valor) {
  return new Intl.NumberFormat('es-CO', {
    style: 'currency',
    currency: 'COP',
    maximumFractionDigits: 0
  }).format(valor)
}

function agregarAlPedido(pizza) {
  pedido.value.push({
    idLinea: siguienteId++,
    nombre: pizza.nombre,
    tamano: tamanoElegido.value,
    precio: pizza.precios[tamanoElegido.value]
  })
}

function quitarDelPedido(idLinea) {
  pedido.value = pedido.value.filter((item) => item.idLinea !== idLinea)
}

function irAPagar() {
  if (pedido.value.length === 0) return
  errorPago.value = ''
  etapa.value = 'pago'
}

function volverAlPedido() {
  errorPago.value = ''
  etapa.value = 'pedido'
}

function confirmarPago() {
  if (!clienteNombre.value.trim() || !clienteDireccion.value.trim()) {
    errorPago.value = 'Escribe tu nombre y la dirección de entrega.'
    return
  }
  if (metodoPago.value === 'efectivo' && (!pagaCon.value || pagaCon.value < total.value)) {
    errorPago.value = 'El valor con el que pagas debe ser igual o mayor al total.'
    return
  }

  recibo.value = {
    numero: Math.floor(1000 + Math.random() * 9000),
    nombre: clienteNombre.value.trim(),
    direccion: clienteDireccion.value.trim(),
    metodo: metodos.find((m) => m.valor === metodoPago.value).etiqueta,
    lineas: [...pedido.value],
    total: total.value,
    cambio: metodoPago.value === 'efectivo' ? cambio.value : 0
  }

  pedido.value = []
  errorPago.value = ''
  etapa.value = 'listo'
}

function nuevoPedido() {
  recibo.value = null
  clienteNombre.value = ''
  clienteDireccion.value = ''
  metodoPago.value = 'efectivo'
  pagaCon.value = null
  etapa.value = 'pedido'
}


async function cargarPizzas() {
  try {
    const respuesta = await fetch(URL_API)
    if (!respuesta.ok) throw new Error('La API respondió con error ' + respuesta.status)
    pizzas.value = await respuesta.json()
    errorApi.value = ''
  } catch (e) {
    errorApi.value = 'No se pudo conectar con la API. ¿Ejecutaste npm run api?'
  }
}

onMounted(cargarPizzas)

async function agregarSabor() {
  if (!nuevoNombre.value.trim() || !nuevoPersonal.value || !nuevoMediana.value || !nuevoFamiliar.value) {
    error.value = 'Escribe el nombre del sabor y sus tres precios.'
    return
  }

  const nuevaPizza = {
    nombre: nuevoNombre.value.trim(),
    ingredientes: nuevosIngredientes.value.trim() || 'Receta de la casa',
    precios: {
      personal: nuevoPersonal.value,
      mediana: nuevoMediana.value,
      familiar: nuevoFamiliar.value
    }
  }

  try {
    const respuesta = await fetch(URL_API, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(nuevaPizza)
    })
    if (!respuesta.ok) throw new Error('La API respondió con error ' + respuesta.status)
    const pizzaGuardada = await respuesta.json()
    pizzas.value.push(pizzaGuardada)
  } catch (e) {
    error.value = 'No se pudo guardar el sabor. ¿Ejecutaste npm run api?'
    return
  }

  nuevoNombre.value = ''
  nuevosIngredientes.value = ''
  nuevoPersonal.value = null
  nuevoMediana.value = null
  nuevoFamiliar.value = null
  error.value = ''
}
</script>

<template>
  <div class="pagina">
    <header class="encabezado">
      <h1>Pizzería La Esquina</h1>
      <p>Horno de leña en la esquina del barrio. Elige el tamaño, arma tu pedido y mira cómo cambia el total.</p>
    </header>

    <main class="contenido">
      <section class="menu">
        <fieldset class="tamanos">
          <legend>Tamaño</legend>
          <label
            v-for="t in tamanos"
            :key="t.valor"
            class="tamano"
            :class="['tamano--' + t.valor, { activo: tamanoElegido === t.valor }]"
          >
            <input type="radio" name="tamano" :value="t.valor" v-model="tamanoElegido" />
            <span class="circulo" aria-hidden="true"></span>
            <span class="tamano-texto">
              <strong>{{ t.etiqueta }}</strong>
              <small>{{ t.porciones }}</small>
            </span>
          </label>
        </fieldset>

        <p v-if="errorApi" class="error">{{ errorApi }}</p>
        <ul class="lista-pizzas">
          <li v-for="pizza in pizzas" :key="pizza.id" class="pizza">
            <div class="pizza-info">
              <h2>{{ pizza.nombre }}</h2>
              <p>{{ pizza.ingredientes }}</p>
              <p class="otros-precios">
                Personal {{ formatoPesos(pizza.precios.personal) }} /
                Mediana {{ formatoPesos(pizza.precios.mediana) }} /
                Familiar {{ formatoPesos(pizza.precios.familiar) }}
              </p>
            </div>
            <div class="pizza-accion">
              <span class="precio">{{ formatoPesos(pizza.precios[tamanoElegido]) }}</span>
              <button type="button" class="boton" @click="agregarAlPedido(pizza)">
                Agregar {{ tamanoElegido }}
              </button>
            </div>
          </li>
        </ul>

        <form class="formulario" @submit.prevent="agregarSabor">
          <h2>Agregar un sabor al menú</h2>

          <label class="campo campo--ancho">
            Nombre del sabor
            <input v-model="nuevoNombre" type="text" placeholder="Ej: Mexicana" />
          </label>

          <p class="vista-previa">
            Escribiendo: <strong>{{ nuevoNombre || '…' }}</strong>
          </p>

          <label class="campo campo--ancho">
            Ingredientes
            <input v-model="nuevosIngredientes" type="text" placeholder="Ej: Carne, jalapeños y fríjol" />
          </label>

          <div class="precios-nuevos">
            <label class="campo">
              Personal
              <input v-model.number="nuevoPersonal" type="number" min="0" step="500" placeholder="15000" />
            </label>
            <label class="campo">
              Mediana
              <input v-model.number="nuevoMediana" type="number" min="0" step="500" placeholder="30000" />
            </label>
            <label class="campo">
              Familiar
              <input v-model.number="nuevoFamiliar" type="number" min="0" step="500" placeholder="45000" />
            </label>
          </div>

          <p v-if="error" class="error">{{ error }}</p>

          <button type="submit" class="boton boton--receta">Agregar sabor</button>
        </form>
      </section>

      <aside class="pedido">
        <div class="horno" aria-hidden="true">
          <div class="cupula">
            <div class="arco">
              <div class="boca">
                <div :key="cantidad" class="fuego">
                  <span class="resplandor"></span>
                  <span class="llama llama--1"></span>
                  <span class="llama llama--2"></span>
                  <span class="llama llama--3"></span>
                  <span class="lena"></span>
                </div>
                <span :key="'pizza-' + cantidad" class="pizza-al-horno" :data-cantidad="cantidad"></span>
              </div>
            </div>
          </div>
          <div class="solera"></div>
        </div>

        <div class="comanda">
          <h2>{{ etapa === 'pago' ? 'Pagar pedido' : etapa === 'listo' ? '¡Pedido pagado!' : 'Tu pedido' }}</h2>

          <div v-if="etapa === 'listo' && recibo" class="recibo">
            <p class="recibo-numero">Pedido n.º {{ recibo.numero }}</p>
            <p>Gracias, <strong>{{ recibo.nombre }}</strong>. Tu pedido va para <strong>{{ recibo.direccion }}</strong>.</p>
            <ul class="lineas">
              <li v-for="item in recibo.lineas" :key="item.idLinea" class="linea linea--recibo">
                <div>
                  <strong>{{ item.nombre }}</strong>
                  <small>{{ item.tamano }}</small>
                </div>
                <span>{{ formatoPesos(item.precio) }}</span>
              </li>
            </ul>
            <div class="total">
              <span>Pagado con {{ recibo.metodo }}</span>
              <strong>{{ formatoPesos(recibo.total) }}</strong>
            </div>
            <p v-if="recibo.cambio > 0" class="nota-pago">Tus vueltas: {{ formatoPesos(recibo.cambio) }}</p>
            <button type="button" class="boton boton--pagar" @click="nuevoPedido">Hacer otro pedido</button>
          </div>

          <form v-else-if="etapa === 'pago'" class="form-pago" @submit.prevent="confirmarPago">
            <div class="total total--arriba">
              <span>{{ cantidad }} {{ cantidad === 1 ? 'pizza' : 'pizzas' }}</span>
              <strong>{{ formatoPesos(total) }}</strong>
            </div>

            <label class="campo-pago">
              Nombre
              <input v-model="clienteNombre" type="text" autocomplete="name" placeholder="Ej: Ana Pérez" />
            </label>
            <label class="campo-pago">
              Dirección de entrega
              <input v-model="clienteDireccion" type="text" autocomplete="street-address" placeholder="Ej: Calle 10 # 5-20" />
            </label>

            <fieldset class="metodos">
              <legend>Método de pago</legend>
              <label v-for="m in metodos" :key="m.valor" class="metodo" :class="{ activo: metodoPago === m.valor }">
                <input type="radio" name="metodo" :value="m.valor" v-model="metodoPago" />
                {{ m.etiqueta }}
              </label>
            </fieldset>

            <template v-if="metodoPago === 'efectivo'">
              <label class="campo-pago">
                ¿Con cuánto pagas?
                <input v-model.number="pagaCon" type="number" min="0" step="1000" :placeholder="total" />
              </label>
              <p v-if="pagaCon && cambio >= 0" class="nota-pago">Vueltas: {{ formatoPesos(cambio) }}</p>
            </template>
            <p v-else-if="metodoPago === 'tarjeta'" class="nota-pago">El domiciliario lleva el datáfono.</p>
            <p v-else class="nota-pago">Al confirmar te enviamos el número de Nequi para transferir.</p>

            <p v-if="errorPago" class="error error--pago">{{ errorPago }}</p>

            <div class="acciones-pago">
              <button type="button" class="quitar" @click="volverAlPedido">Volver</button>
              <button type="submit" class="boton boton--pagar">Confirmar pago</button>
            </div>
          </form>

          <div v-else-if="pedido.length === 0" class="vacio">
            <p><strong>Tu pedido está vacío.</strong></p>
            <p>Elige un tamaño y presiona «Agregar» en cualquier pizza.</p>
          </div>

          <div v-else>
            <ul class="lineas">
              <li v-for="item in pedido" :key="item.idLinea" class="linea">
                <div>
                  <strong>{{ item.nombre }}</strong>
                  <small>{{ item.tamano }}</small>
                </div>
                <span>{{ formatoPesos(item.precio) }}</span>
                <button
                  type="button"
                  class="quitar"
                  :aria-label="'Quitar ' + item.nombre"
                  @click="quitarDelPedido(item.idLinea)"
                >
                  Quitar
                </button>
              </li>
            </ul>

            <div class="total">
              <span>{{ cantidad }} {{ cantidad === 1 ? 'pizza' : 'pizzas' }}</span>
              <strong :key="total">{{ formatoPesos(total) }}</strong>
            </div>

            <button type="button" class="boton boton--pagar" @click="irAPagar">
              Pagar {{ formatoPesos(total) }}
            </button>
          </div>
        </div>
      </aside>
    </main>
  </div>
</template>

<style scoped>
.pagina {
  --dibujo-pizza:
    radial-gradient(circle at 30% 35%, var(--pepperoni) 0 11%, transparent 12%),
    radial-gradient(circle at 66% 30%, var(--pepperoni) 0 10%, transparent 11%),
    radial-gradient(circle at 55% 68%, var(--pepperoni) 0 11%, transparent 12%),
    radial-gradient(circle at 28% 70%, var(--queso) 0 9%, transparent 10%),
    radial-gradient(circle at 72% 55%, var(--queso) 0 8%, transparent 9%),
    radial-gradient(circle, var(--tomate) 0 68%, var(--corteza) 70% 80%, var(--masa) 82%);

  max-width: 1180px;
  margin: 0 auto;
  padding: 3.5rem 1.25rem 5rem;
  display: grid;
  grid-template-columns: minmax(0, 1fr) 360px;
  grid-template-rows: auto 1fr;
  grid-template-areas:
    'encabezado pedido'
    'menu       pedido';
  column-gap: 3.5rem;
  row-gap: 2.75rem;
  align-items: start;
}

.contenido { display: contents; }

.encabezado { grid-area: encabezado; }

.encabezado h1 {
  font-size: clamp(2.75rem, 6.5vw, 4.5rem);
  line-height: 0.98;
  max-width: 9ch;
  color: var(--ceniza);
  text-shadow:
    2px 0 0 rgba(255, 194, 71, 0.85),
    5px 1px 14px rgba(255, 122, 26, 0.45);
}

.encabezado p {
  margin: 1.25rem 0 0;
  max-width: 32rem;
  font-size: 1.125rem;
  color: var(--humo);
}

.menu {
  grid-area: menu;
  min-width: 0;
}

.tamanos {
  min-width: 0;
  border: none;
  padding: 0;
  margin: 0 0 2.5rem;
  display: flex;
  gap: 2.25rem;
  flex-wrap: wrap;
  align-items: flex-end;
}

.tamanos legend {
  font-family: 'Alfa Slab One', Georgia, serif;
  font-size: 1.3rem;
  color: var(--ceniza);
  margin-bottom: 1.25rem;
}

.tamano {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 1.1rem;
  cursor: pointer;
  text-align: center;
}

.tamano input {
  position: absolute;
  opacity: 0;
  pointer-events: none;
}

.tamano:focus-within .circulo {
  outline: 3px solid var(--llama);
  outline-offset: 14px;
}

.circulo {
  display: block;
  border-radius: 50%;
  background: radial-gradient(circle at 40% 35%, #f7e1b5, var(--masa) 70%);
  box-shadow:
    0 0 0 9px var(--madera),
    0 0 0 11px var(--madera-oscura),
    0 14px 24px 6px rgba(0, 0, 0, 0.45);
  transition: transform 0.35s cubic-bezier(0.3, 1.4, 0.5, 1), box-shadow 0.35s;
}

.tamano--personal .circulo { width: 52px; height: 52px; }
.tamano--mediana .circulo  { width: 76px; height: 76px; }
.tamano--familiar .circulo { width: 104px; height: 104px; }

.tamano:hover .circulo { transform: translateY(-3px); }

.tamano.activo .circulo {
  background: var(--dibujo-pizza);
  transform: rotate(40deg);
  box-shadow:
    0 0 0 9px var(--madera),
    0 0 0 11px var(--madera-oscura),
    0 0 46px 14px rgba(255, 122, 26, 0.4);
}

.tamano-texto {
  display: flex;
  flex-direction: column;
  line-height: 1.25;
}

.tamano-texto strong { font-size: 1.05rem; }

.tamano-texto small { color: var(--humo); }

.tamano.activo .tamano-texto strong { color: var(--llama); }

.lista-pizzas {
  list-style: none;
  margin: 0 0 2.75rem;
  padding: 0.75rem 0;
  color: var(--tinta);
  border-radius: 18px;
  background:
    linear-gradient(90deg, rgba(0, 0, 0, 0.12), transparent 18%, transparent 78%, rgba(255, 190, 110, 0.28)),
    repeating-linear-gradient(178deg, transparent 0 9px, rgba(90, 55, 25, 0.13) 9px 11px, transparent 11px 23px),
    var(--madera);
  box-shadow:
    inset 0 2px 0 rgba(255, 230, 190, 0.35),
    inset 0 -4px 0 var(--madera-oscura),
    0 26px 40px -22px rgba(0, 0, 0, 0.85);
}

.pizza {
  display: flex;
  justify-content: space-between;
  gap: 1.5rem;
  padding: 1.35rem 1.75rem;
  border-bottom: 2px solid rgba(60, 35, 15, 0.22);
}

.pizza:last-child { border-bottom: none; }

.pizza h2 {
  font-size: 1.5rem;
  color: #3a200d;
  text-shadow: 0 1px 0 rgba(255, 225, 180, 0.45);
}

.pizza-info p {
  margin: 0.35rem 0 0;
  max-width: 36rem;
}

.otros-precios {
  font-size: 0.875rem;
  font-variant-numeric: tabular-nums;
}

.pizza-accion {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  justify-content: center;
  gap: 0.6rem;
  flex-shrink: 0;
}

.precio {
  font-family: 'Alfa Slab One', Georgia, serif;
  font-size: 1.6rem;
  color: #3a200d;
  text-shadow: 0 1px 0 rgba(255, 225, 180, 0.45);
  font-variant-numeric: tabular-nums;
}

.boton {
  background: linear-gradient(#3a2a22, var(--carbon));
  color: var(--llama);
  border: none;
  border-radius: 8px;
  padding: 0.6rem 1.15rem;
  font-weight: 700;
  white-space: nowrap;
  cursor: pointer;
  box-shadow: inset 0 1px 0 rgba(255, 220, 180, 0.15), 0 4px 0 #120c0a;
  transition: transform 0.1s, box-shadow 0.15s, color 0.15s;
}

.boton:hover {
  color: #fff1c7;
  box-shadow: inset 0 1px 0 rgba(255, 220, 180, 0.15), 0 4px 0 #120c0a, 0 0 18px rgba(255, 122, 26, 0.55);
}

.boton:active {
  transform: translateY(3px);
  box-shadow: inset 0 1px 0 rgba(255, 220, 180, 0.15), 0 1px 0 #120c0a;
}

.boton--receta {
  background: var(--madera);
  color: var(--tinta);
  box-shadow: inset 0 1px 0 rgba(255, 230, 190, 0.4), 0 4px 0 var(--madera-oscura);
}
.boton--receta:hover {
  color: var(--tinta);
  box-shadow: inset 0 1px 0 rgba(255, 230, 190, 0.4), 0 4px 0 var(--madera-oscura), 0 0 18px rgba(255, 122, 26, 0.35);
}
.boton--receta:active { box-shadow: 0 1px 0 var(--madera-oscura); }

.formulario {
  background: var(--carbon);
  border: 1px solid rgba(217, 207, 196, 0.12);
  border-radius: 6px;
  padding: 1.75rem;
  box-shadow: 0 26px 40px -26px rgba(0, 0, 0, 0.9);
}

.formulario h2 {
  font-size: 1.3rem;
  color: var(--ceniza);
  margin-bottom: 1.25rem;
}

.campo {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
  font-weight: 600;
  margin-bottom: 1rem;
}

.campo input {
  width: 100%;
  min-width: 0;
  padding: 0.45rem 0.1rem;
  border: none;
  border-bottom: 2px dashed rgba(217, 207, 196, 0.45);
  border-radius: 0;
  background: transparent;
  color: var(--ceniza);
  font-size: 1.125rem;
  font-weight: 500;
}

.campo input::placeholder { color: #8a7d72; }

.campo input:focus {
  border-bottom: 2px solid var(--llama);
  outline: none;
}

.precios-nuevos {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 0.75rem;
}

.vista-previa {
  margin: 0 0 1.1rem;
  color: var(--humo);
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 0.6rem;
}

.vista-previa strong {
  font-family: 'Alfa Slab One', Georgia, serif;
  font-weight: 400;
  font-size: 1.2rem;
  color: #3a200d;
  text-shadow: 0 1px 0 rgba(255, 225, 180, 0.45);
  background:
    repeating-linear-gradient(178deg, transparent 0 7px, rgba(90, 55, 25, 0.13) 7px 9px, transparent 9px 17px),
    var(--madera);
  padding: 0.2rem 0.85rem;
  border-radius: 6px;
  box-shadow: inset 0 -3px 0 var(--madera-oscura);
  max-width: 100%;
  overflow-wrap: anywhere;
}

.error {
  background: rgba(200, 50, 31, 0.2);
  color: var(--ceniza);
  border-left: 4px solid var(--brasa);
  padding: 0.6rem 0.8rem;
  border-radius: 4px;
}

.pedido {
  grid-area: pedido;
  position: sticky;
  top: 1.5rem;
}

.horno {
  position: relative;
  padding-inline: 6px;
}

.cupula {
  position: relative;
  aspect-ratio: 5 / 3.4;
  border-radius: 50% 50% 10px 10px / 72% 72% 10px 10px;
  background:
    radial-gradient(ellipse 70% 55% at 50% 100%, rgba(255, 122, 26, 0.38), transparent 70%),
    linear-gradient(90deg, rgba(0, 0, 0, 0.45), transparent 30%, transparent 70%, rgba(0, 0, 0, 0.3)),
    linear-gradient(rgba(0, 0, 0, 0.25), transparent 40%),
    url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='40' height='24'%3E%3Cpath d='M0 1H40M0 13H40M1 0V12M21 12V24' stroke='%23000' stroke-opacity='.4' stroke-width='2' fill='none'/%3E%3C/svg%3E"),
    var(--ladrillo);
  box-shadow: 0 0 60px rgba(255, 122, 26, 0.18);
}

.arco {
  position: absolute;
  left: 50%;
  bottom: 0;
  width: 62%;
  height: 64%;
  transform: translateX(-50%);
  padding: 12px 12px 0;
  border-radius: 50% 50% 0 0 / 82% 82% 0 0;
  background: repeating-conic-gradient(from -90deg at 50% 100%, var(--ladrillo-oscuro) 0 8deg, #2a120a 8deg 9deg);
}

.boca {
  position: relative;
  height: 100%;
  overflow: hidden;
  border-radius: 50% 50% 0 0 / 82% 82% 0 0;
  background: radial-gradient(ellipse at 50% 100%, #3d1a0c, #120a07 75%);
}

.fuego {
  position: absolute;
  inset: 0;
  animation: avivar 1.4s ease-out;
}

@keyframes avivar {
  0%   { filter: brightness(1.5); transform: scale(1.25); transform-origin: 50% 100%; }
  100% { filter: brightness(1); transform: scale(1); transform-origin: 50% 100%; }
}

.resplandor {
  position: absolute;
  inset: 20% -20% -30%;
  background: radial-gradient(ellipse at 50% 85%, rgba(255, 194, 71, 0.75), rgba(255, 122, 26, 0.35) 35%, transparent 65%);
}

.llama {
  position: absolute;
  bottom: 14%;
  width: 26%;
  aspect-ratio: 1;
  border-radius: 50% 0 50% 50%;
  background: radial-gradient(circle at 60% 60%, #fff3c4, var(--llama) 30%, var(--brasa) 62%, rgba(255, 80, 20, 0) 75%);
  transform: rotate(-45deg);
  filter: blur(1px);
  mix-blend-mode: screen;
  animation: titilar 1.6s ease-in-out infinite alternate;
}

.llama--1 { left: 22%; animation-delay: -0.4s; }
.llama--2 { left: 38%; width: 32%; bottom: 18%; animation-duration: 1.2s; }
.llama--3 { left: 54%; animation-delay: -0.9s; animation-duration: 1.9s; }

@keyframes titilar {
  0%   { transform: rotate(-45deg) scale(1); opacity: 0.9; }
  50%  { transform: rotate(-42deg) scale(1.12, 1.2); opacity: 1; }
  100% { transform: rotate(-48deg) scale(0.92, 1.05); opacity: 0.85; }
}

.lena {
  position: absolute;
  left: 50%;
  bottom: 9%;
  width: 46%;
  height: 9%;
  transform: translateX(-50%);
}

.lena::before,
.lena::after {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: 999px;
  background: linear-gradient(#5a3418, #2a160a);
  box-shadow: inset 0 2px 0 rgba(255, 150, 60, 0.6);
}

.lena::before { transform: rotate(9deg); }
.lena::after  { transform: rotate(-9deg); }

.pizza-al-horno {
  position: absolute;
  left: 50%;
  bottom: 4%;
  width: 34%;
  aspect-ratio: 1;
  border-radius: 50%;
  background: var(--dibujo-pizza);
  transform: translateX(-50%) scaleY(0.42);
  box-shadow: 0 0 18px rgba(255, 150, 50, 0.7);
  animation: meter-al-horno 0.9s cubic-bezier(0.2, 0.8, 0.3, 1);
}

@keyframes meter-al-horno {
  0%   { transform: translateX(-320%) scaleY(0.42) rotate(-60deg); }
  100% { transform: translateX(-50%) scaleY(0.42) rotate(0); }
}

.pizza-al-horno[data-cantidad='0'] { display: none; }

.solera {
  height: 18px;
  margin: 0 -6px;
  border-radius: 4px;
  background:
    radial-gradient(ellipse 40% 100% at 50% 0%, rgba(255, 122, 26, 0.5), transparent),
    linear-gradient(#6b5a50, #3e322c);
  box-shadow: 0 10px 20px -6px rgba(0, 0, 0, 0.8);
}

.comanda {
  position: relative;
  margin: 2.6rem 0.75rem 0;
  background: var(--ceniza);
  color: var(--tinta);
  padding: 1.6rem 1.5rem 2.2rem;
  transform: rotate(-1.2deg);
  transform-origin: 50% 0;
  -webkit-mask:
    linear-gradient(#000 0 0) top / 100% calc(100% - 10px) no-repeat,
    conic-gradient(from -45deg at bottom, transparent, #000 1deg 89deg, transparent 90deg) bottom / 20px 10px repeat-x;
  mask:
    linear-gradient(#000 0 0) top / 100% calc(100% - 10px) no-repeat,
    conic-gradient(from -45deg at bottom, transparent, #000 1deg 89deg, transparent 90deg) bottom / 20px 10px repeat-x;
}

.horno::after {
  content: '';
  position: absolute;
  left: 50%;
  top: 100%;
  width: 18px;
  height: calc(2.6rem + 14px);
  transform: translateX(-50%);
  border: 3px solid #9b8e82;
  border-top: 0;
  border-radius: 0 0 10px 10px;
  z-index: 1;
}

.comanda h2 {
  font-size: 1.5rem;
  margin-bottom: 1rem;
  padding-bottom: 0.8rem;
  border-bottom: 2px dashed rgba(36, 23, 15, 0.3);
}

.vacio p { margin: 0 0 0.5rem; }
.vacio p:last-child { color: #5c4d42; }

.lineas {
  list-style: none;
  margin: 0;
  padding: 0;
}

.linea {
  display: grid;
  grid-template-columns: 1fr auto auto;
  align-items: center;
  gap: 0.75rem;
  padding: 0.7rem 0.4rem;
  margin-inline: -0.4rem;
  border-bottom: 1px dashed rgba(36, 23, 15, 0.3);
  font-variant-numeric: tabular-nums;
  animation: salir-del-horno 0.7s ease-out;
}

@keyframes salir-del-horno {
  from {
    opacity: 0;
    transform: translateY(-12px);
    background: rgba(255, 122, 26, 0.45);
  }
  to { background: transparent; }
}

.linea div {
  display: flex;
  flex-direction: column;
}

.linea small {
  text-transform: capitalize;
  color: #5c4d42;
}

.quitar {
  background: none;
  border: 1px solid rgba(36, 23, 15, 0.35);
  color: var(--tinta);
  border-radius: 6px;
  padding: 0.25rem 0.65rem;
  cursor: pointer;
  font-size: 0.85rem;
}

.quitar:hover {
  background: var(--tinta);
  color: var(--ceniza);
}

.total {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-top: 1rem;
  padding-top: 0.8rem;
  border-top: 3px double var(--tinta);
}

.total strong {
  font-family: 'Alfa Slab One', Georgia, serif;
  font-size: 1.9rem;
  font-weight: 400;
  font-variant-numeric: tabular-nums;
  color: var(--ladrillo);
  animation: soplar 1.1s ease-out;
}

@keyframes soplar {
  0% {
    color: var(--brasa);
    text-shadow: 0 0 14px rgba(255, 122, 26, 0.9), 0 0 2px var(--llama);
  }
}

.boton--pagar {
  display: block;
  width: 100%;
  margin-top: 1.25rem;
  padding: 0.85rem 1rem;
  font-size: 1.05rem;
}

.form-pago { display: flex; flex-direction: column; gap: 0.9rem; }

.total--arriba { margin-top: 0; padding-top: 0; border-top: none; }

.campo-pago {
  display: flex;
  flex-direction: column;
  gap: 0.3rem;
  font-weight: 600;
}

.campo-pago input {
  padding: 0.45rem 0.1rem;
  border: none;
  border-bottom: 2px dashed rgba(36, 23, 15, 0.4);
  background: transparent;
  color: var(--tinta);
  font-size: 1rem;
}

.campo-pago input:focus { outline: none; border-bottom: 2px solid var(--ladrillo); }

.metodos {
  border: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
}

.metodos legend { font-weight: 600; margin-bottom: 0.4rem; }

.metodo {
  border: 1px solid rgba(36, 23, 15, 0.35);
  border-radius: 6px;
  padding: 0.35rem 0.7rem;
  cursor: pointer;
  font-size: 0.9rem;
}

.metodo input { position: absolute; opacity: 0; pointer-events: none; }
.metodo:focus-within { outline: 2px solid var(--ladrillo); outline-offset: 2px; }
.metodo.activo { background: var(--tinta); color: var(--ceniza); }

.nota-pago { margin: 0; color: #5c4d42; font-size: 0.95rem; }

.error--pago { margin: 0; color: var(--tinta); }

.acciones-pago { display: flex; gap: 0.75rem; align-items: center; }
.acciones-pago .boton--pagar { margin-top: 0; flex: 1; }

.recibo p { margin: 0 0 0.75rem; }
.recibo-numero {
  font-family: 'Alfa Slab One', Georgia, serif;
  color: var(--ladrillo);
  font-size: 1.15rem;
}
.linea--recibo { grid-template-columns: 1fr auto; }

@media (max-width: 860px) {
  .pagina {
    grid-template-columns: minmax(0, 1fr);
    grid-template-rows: auto;
    grid-template-areas: 'encabezado' 'menu' 'pedido';
    padding-top: 2.25rem;
  }
  .pedido { position: static; max-width: 420px; width: 100%; justify-self: center; }
  .tamanos { gap: 1.75rem; }
  .pizza { flex-direction: column; padding-inline: 1.25rem; }
  .pizza-accion { flex-direction: row; justify-content: space-between; align-items: center; }
  .precios-nuevos { grid-template-columns: 1fr; }
}
</style>