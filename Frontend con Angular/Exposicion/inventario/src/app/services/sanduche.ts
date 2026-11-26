import { Injectable } from "@angular/core";
import { HttpClient } from "@angular/common/http";
import { Observable } from "rxjs";
import { Sanduche } from "../model/sanduche";

@Injectable({providedIn: 'root'})

export class SanducheService{
    
    private apiUrl = 'http://localhost:8082/api/sanduches';

    constructor(private http:HttpClient){}

    getSanduches():Observable<Sanduche[]>{
        return this.http.get<Sanduche[]>(this.apiUrl);
    }

    crearSanduche(s: Sanduche): Observable<Sanduche>{
        return this.http.post<Sanduche>(`${this.apiUrl}/registrar`, s);
    }

    eliminarSanduche(id: number): Observable<void>{
        return this.http.delete<void>(`${this.apiUrl}/${id}`);
    }

}