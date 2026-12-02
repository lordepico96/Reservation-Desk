import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { switchMap } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class Auth {

  private http = inject(HttpClient);
  private apiUrl = '/api/v1/auth';

  // Obtener el token CSRF desde Spring Boot.
  obtenerCsrf() {
    return this.http.get(`${this.apiUrl}/csrf`, {
      responseType: 'text'
    });
  }

  // Iniciar sesión administrativa.
  iniciarSesion(correo: string, contrasena: string) {

    return this.obtenerCsrf().pipe(

      switchMap(() =>
        this.http.post(
          `${this.apiUrl}/login`,
          { correo, contrasena },
          { responseType: 'text' }
        )
      )

    );
  }

  // Consultar la sesión administrativa actual.
  obtenerAdministradorActual() {

    return this.http.get(`${this.apiUrl}/me`, {
      responseType: 'text'
    });

  }

  // Cerrar sesión administrativa.
  cerrarSesion() {

    return this.obtenerCsrf().pipe(

      switchMap(() =>
        this.http.post(
          `${this.apiUrl}/logout`,
          {},
          { responseType: 'text' }
        )
      )

    );
  }

}