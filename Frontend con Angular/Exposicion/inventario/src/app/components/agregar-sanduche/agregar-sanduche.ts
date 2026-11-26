import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Sanduche } from '../../model/sanduche'
import { SanducheService } from '../../services/sanduche';

@Component({
  selector: 'app-form-sanduche',
  imports: [FormsModule, RouterLink],
  templateUrl: './agregar-sanduche.html',
  styleUrl: './agregar-sanduche.css'
})
export class FormSanduche implements OnInit {
  sanduche: Sanduche = { nombre: '', descripcion: '', precio: 0, cantidad: 0, imagen: '' };
  editando = false;

  constructor(
    private servicio: SanducheService,
    private router: Router,
    private ruta: ActivatedRoute,
    private cdr: ChangeDetectorRef         
  ) {}

  ngOnInit() {
    const id = this.ruta.snapshot.paramMap.get('id');
    console.log('ID recibido:', id);
  }

  MtGuardar() {
    const peticion = 
      this.servicio.crearSanduche(this.sanduche);

    peticion.subscribe(() => this.router.navigate(['/sanduches']));
  }
}