import {
  Component,
  signal,
  inject,
  OnInit
} from '@angular/core';

import { FormsModule } from '@angular/forms';

import {
  SeleccionCelador,
  CeladorDisponible
} from '../../services/seleccion-celador';

import { Usuario as UsuarioService } from '../../services/usuario';

@Component({
  selector: 'app-usuario',
  imports: [FormsModule],
  templateUrl: './usuario.html',
  styleUrl: './usuario.css'
})
export class Usuario implements OnInit {

  // ==========================================
  // 1. SERVICIOS
  // ==========================================

  private seleccionService = inject(SeleccionCelador);
  private usuarioService = inject(UsuarioService);

  // ==========================================
  // 2. ESTADOS DEL MÓDULO
  // ==========================================

  celadores = signal<CeladorDisponible[]>([]);

  turnoActual = this.seleccionService.turnoActual;

  cargando = signal(false);
  seleccionando = signal(false);
  registrando = signal(false);

  mensajeError = signal('');
  mensajeExito = signal('');

  provisionalAbierto = signal(false);

  nombre = '';
  telefono = '';
  correo = '';

  // ==========================================
  // 3. TEMPORIZADOR GLOBAL
  // ==========================================

  segundosRestantes = this.seleccionService.segundosRestantes;

  tiempoRestante = this.seleccionService.tiempoRestante;

  // ==========================================
  // 4. INICIAR EL MÓDULO
  // ==========================================

  ngOnInit(): void {

    this.cargarCeladores();
    this.consultarTurnoActual();

  }

  // ==========================================
  // 5. CONSULTAR CELADORES DISPONIBLES
  // ==========================================

  cargarCeladores(): void {

    this.cargando.set(true);

    this.seleccionService.listarDisponibles().subscribe({

      next: (datos) => {

        this.celadores.set(datos);
        this.cargando.set(false);

      },

      error: () => {

        this.cargando.set(false);

        this.mensajeError.set(
          'No fue posible consultar los celadores.'
        );

      }

    });

  }

  // ==========================================
  // 6. CONSULTAR TURNO ACTUAL
  // ==========================================

  consultarTurnoActual(): void {

    this.seleccionService.obtenerActual().subscribe({

      next: (turno) => {

        this.seleccionService.establecerTurno(turno);

      },

      error: (error) => {

        this.turnoActual.set(null);

        this.seleccionService.actualizarTemporizador();

        if (
          error.status !== 401 ||
          error.error?.mensaje === 'Dispositivo no autorizado'
        ) {

          this.mensajeError.set(
            error.error?.mensaje ||
            'No fue posible consultar el turno.'
          );

        }

      }

    });

  }

  // ==========================================
  // 7. SELECCIONAR O REEMPLAZAR CELADOR
  // ==========================================

  seleccionarCelador(celador: CeladorDisponible): void {

    if (this.seleccionando()) return;

    if (this.turnoActual()?.idUsuario === celador.idUsuario) {
      return;
    }

    this.mensajeError.set('');
    this.mensajeExito.set('');

    this.seleccionando.set(true);

    this.seleccionService
      .seleccionarCelador(celador.idUsuario)
      .subscribe({

        next: (respuesta) => {

          this.seleccionando.set(false);

          // Actualizar el turno global.

          this.seleccionService.establecerTurno({

            idUsuario: respuesta.idUsuario,
            nombre: celador.nombre,
            venceEn: respuesta.venceEn

          });

          this.mensajeExito.set(
            'Celador seleccionado correctamente.'
          );

        },

        error: (error) => {

          this.seleccionando.set(false);

          this.mensajeError.set(
            error.error?.mensaje ||
            'No fue posible seleccionar el celador.'
          );

        }

      });

  }

  // ==========================================
  // 8. ABRIR FORMULARIO PROVISIONAL
  // ==========================================

  abrirProvisional(): void {

    this.nombre = '';
    this.telefono = '';
    this.correo = '';

    this.mensajeError.set('');
    this.mensajeExito.set('');

    this.provisionalAbierto.set(true);

  }

  // ==========================================
  // 9. CERRAR FORMULARIO PROVISIONAL
  // ==========================================

  cerrarProvisional(): void {

    if (this.registrando()) return;

    this.provisionalAbierto.set(false);
    this.mensajeError.set('');

  }

  // ==========================================
  // 10. REGISTRAR CELADOR PROVISIONAL
  // ==========================================

  registrarProvisional(): void {

    if (this.registrando()) return;

    this.mensajeError.set('');
    this.mensajeExito.set('');

    if (!this.nombre.trim()) {

      this.mensajeError.set(
        'El nombre completo es obligatorio.'
      );

      return;

    }

    this.registrando.set(true);

    this.usuarioService.registrarCeladorProvisional({

      nombre: this.nombre.trim(),
      telefono: this.telefono.trim() || null,
      correo: this.correo.trim() || null

    }).subscribe({

      next: () => {

        this.registrando.set(false);
        this.cerrarProvisional();

        this.mensajeExito.set(
          'Celador provisional registrado correctamente.'
        );

        this.cargarCeladores();

      },

      error: (error) => {

        this.registrando.set(false);

        this.mensajeError.set(
          error.error?.mensaje ||
          'No fue posible registrar el celador provisional.'
        );

      }

    });

  }

}