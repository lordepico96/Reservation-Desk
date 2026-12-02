import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { switchMap } from 'rxjs';

import { Auth } from './auth';

import {
  Usuario as UsuarioModelo,
  CrearUsuarioDTO,
  ActualizarUsuarioDTO,
  RegistroCeladorDTO
} from '../models/usuario.model';

@Injectable({
  providedIn: 'root'
})
export class Usuario {

  private http = inject(HttpClient);
  private auth = inject(Auth);

  private apiUrl = '/api/v1/usuarios';

  // ==========================================
  // 1. LISTAR TODOS LOS USUARIOS
  // ==========================================

  listarUsuarios() {
    return this.http.get<UsuarioModelo[]>(this.apiUrl);
  }

  // ==========================================
  // 2. BUSCAR USUARIO POR ID
  // ==========================================

  buscarUsuarioPorId(id: number) {
    return this.http.get<UsuarioModelo>(
      `${this.apiUrl}/${id}`
    );
  }

  // ==========================================
  // 3. CREAR CELADOR
  // ==========================================

  crearUsuario(datos: CrearUsuarioDTO) {

    return this.auth.obtenerCsrf().pipe(
      switchMap(() =>
        this.http.post<UsuarioModelo>(
          this.apiUrl,
          datos
        )
      )
    );

  }

  // ==========================================
  // 4. REGISTRAR CELADOR PROVISIONAL
  // ==========================================

  registrarCeladorProvisional(datos: RegistroCeladorDTO) {

    return this.auth.obtenerCsrf().pipe(
      switchMap(() =>
        this.http.post<UsuarioModelo>(
          `${this.apiUrl}/registro-provisional`,
          datos
        )
      )
    );

  }

  // ==========================================
  // 5. APROBAR CELADOR PROVISIONAL
  // ==========================================

  aprobarCelador(id: number) {

    return this.auth.obtenerCsrf().pipe(
      switchMap(() =>
        this.http.patch<UsuarioModelo>(
          `${this.apiUrl}/${id}/aprobar`,
          {}
        )
      )
    );

  }

  // ==========================================
  // 6. ACTUALIZAR CELADOR
  // ==========================================

  actualizarUsuario(
    id: number,
    datos: ActualizarUsuarioDTO
  ) {

    return this.auth.obtenerCsrf().pipe(
      switchMap(() =>
        this.http.put<UsuarioModelo>(
          `${this.apiUrl}/${id}`,
          datos
        )
      )
    );

  }

  // ==========================================
  // 7. DESHABILITAR CELADOR
  // ==========================================

  deshabilitarCelador(id: number) {

    return this.auth.obtenerCsrf().pipe(
      switchMap(() =>
        this.http.patch<UsuarioModelo>(
          `${this.apiUrl}/${id}/deshabilitar`,
          {}
        )
      )
    );

  }

  // ==========================================
  // 8. HABILITAR CELADOR
  // ==========================================

  habilitarCelador(id: number) {

    return this.auth.obtenerCsrf().pipe(
      switchMap(() =>
        this.http.patch<UsuarioModelo>(
          `${this.apiUrl}/${id}/habilitar`,
          {}
        )
      )
    );

  }

}