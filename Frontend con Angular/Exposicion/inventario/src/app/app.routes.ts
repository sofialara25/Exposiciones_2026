import { Routes } from '@angular/router';
import { ListaSanduches } from './components/lista-sanduche/lista-sanduche';
import { FormSanduche } from './components/agregar-sanduche/agregar-sanduche';

export const routes: Routes = [
    {path: '',redirectTo: 'sanduches', pathMatch:'full'},
    {path: 'sanduches', component: ListaSanduches},
    {path: 'nuevo', component: FormSanduche}
];