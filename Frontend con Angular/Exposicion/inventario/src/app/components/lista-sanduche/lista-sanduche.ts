import { Component, OnInit, computed, signal, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router} from '@angular/router';
import { Sanduche } from '../../model/sanduche';
import { SanducheService } from '../../services/sanduche';
import { TarjetaSanduche } from '../tarjeta-sanduches/tarjeta-sanduches';

@Component({
  imports: [FormsModule,TarjetaSanduche],
  selector: 'app-lista-sanduches',
  styleUrl: './lista-sanduche.css',
  templateUrl: './lista-sanduche.html',
})
export class ListaSanduches implements OnInit {

  sanduches = signal<Sanduche[]>([]);
  busqueda = signal('');
  porEliminar = signal<Sanduche | null>(null);

  filtrados = computed(() => {
    const q = this.busqueda().toLowerCase().trim();
    return this.sanduches().filter(p =>
      p.nombre.toLowerCase().includes(q) ||
      (p.descripcion ?? '').toLowerCase().includes(q)
    );
  });

  constructor(private servicio: SanducheService, private router: Router) {}

  ngOnInit() { this.cargar(); }

  cargar() {
    this.servicio.getSanduches().subscribe(datos => this.sanduches.set(datos));
  }

  borrar(p: Sanduche){
    if(p.id === undefined) return;
    this.servicio.eliminarSanduche(p.id).subscribe(()=> this.cargar());
  }


}