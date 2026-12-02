import { Component, signal, inject } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { Auth } from '../../services/auth';

@Component({
  selector: 'app-admin-login',
  imports: [RouterLink, FormsModule],
  templateUrl: './admin-login.html',
  styleUrl: './admin-login.css'
})
export class AdminLogin {

  // Servicios utilizados.
  private auth = inject(Auth);
  private router = inject(Router);

  // Credenciales del administrador.
  correo = '';
  contrasena = '';

  // Estados del formulario.
  mostrarContrasena = signal(false);
  cargando = signal(false);
  mensajeError = signal('');

  // Mostrar u ocultar contraseña.
  alternarContrasena(): void {
    this.mostrarContrasena.update(estado => !estado);
  }

  // Iniciar sesión.
  iniciarSesion(): void {

    if (this.cargando()) {
      return;
    }

    this.mensajeError.set('');

    // Validar campos obligatorios.
    if (!this.correo.trim() || !this.contrasena) {
      this.mensajeError.set('Completa todos los campos.');
      return;
    }

    this.cargando.set(true);

    // Enviar credenciales al backend.
    this.auth.iniciarSesion(
      this.correo.trim(),
      this.contrasena
    ).subscribe({

      // Inicio de sesión exitoso.
      next: () => {
        this.cargando.set(false);
        this.router.navigate(['/admin/panel']);
      },

      // Error de autenticación.
      error: (error) => {
        this.cargando.set(false);

        if (error.status === 401 || error.status === 403) {
          this.mensajeError.set(
            'Credenciales incorrectas o acceso no autorizado.'
          );
        } else {
          this.mensajeError.set(
            'No fue posible iniciar sesión.'
          );
        }
      }

    });

  }

}