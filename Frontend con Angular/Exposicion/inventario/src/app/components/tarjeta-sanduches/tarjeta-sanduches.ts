import { Component, computed, input, output } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { Sanduche } from '../../model/sanduche';

@Component({
  imports: [CurrencyPipe],
  selector: 'app-tarjeta-sanduche',
  styleUrl: './tarjeta-sanduches.css',
  templateUrl: './tarjeta-sanduches.html',
})
export class TarjetaSanduche {

  sanduche = input.required<Sanduche>();
  eliminar = output<Sanduche>();

  imagenDefecto = "https://img.magnific.com/vector-gratis/icono-vectorial-dibujos-animados-sonrientes-sandwiches-lindos-ilustracion-icono-objeto-comida-icono-vector-plano-aislado_138676-11358.jpg?semt=ais_hybrid&w=740&q=80";

  estado = computed(() => {
    const c = this.sanduche().cantidad;
    if (c === 0) return 'agotado';
    if (c <= 5) return 'poco';
    return 'ok';
  });
}