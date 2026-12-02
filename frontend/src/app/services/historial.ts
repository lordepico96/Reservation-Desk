import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { RegistroHistorial } from '../models/historial.model';

@Injectable({
  providedIn: 'root'
})
export class Historial {

  private http = inject(HttpClient);

  private apiUrl = '/api/v1/historial';

  obtenerHistorial() {
    return this.http.get<RegistroHistorial[]>(this.apiUrl);
  }

}