import {
  Component,
  signal,
  inject,
  computed,
  OnInit
} from '@angular/core';

import { RouterLink, Router } from '@angular/router';
import { FormsModule } from '@angular/forms';

import { Auth } from '../../services/auth';
import { Usuario as UsuarioService } from '../../services/usuario';

import {
  Usuario,
  ActualizarUsuarioDTO
} from '../../models/usuario.model';

@Component({
  selector: 'app-admin-panel',
  imports: [RouterLink, FormsModule],
  templateUrl: './admin-panel.html',
  styleUrl: './admin-panel.css'
})
export class AdminPanel implements OnInit {

  // ==========================================
  // 1. SERVICIOS
  // ==========================================

  private auth = inject(Auth);
  private router = inject(Router);
  private usuarioService = inject(UsuarioService);

  // ==========================================
  // 2. ESTADOS DEL PANEL
  // ==========================================

  usuarios = signal<Usuario[]>([]);

  cargando = signal(false);
  guardando = signal(false);
  cerrandoSesion = signal(false);

  mensajeError = signal('');
  mensajeExito = signal('');

  filtro = signal<
    'todos' | 'activos' | 'inactivos' | 'provisionales'
  >('todos');

  busqueda = signal('');

  formularioAbierto = signal(false);
  usuarioEditando = signal<Usuario | null>(null);

  // Campos del formulario.
  nombre = '';
  telefono = '';
  correo = '';

  // ==========================================
  // 3. CARGAR DATOS AL INICIAR
  // ==========================================

  ngOnInit(): void {
    this.cargarUsuarios();
  }

  cargarUsuarios(): void {

    this.cargando.set(true);
    this.mensajeError.set('');

    this.usuarioService.listarUsuarios().subscribe({

      next: (datos) => {
        this.usuarios.set(datos);
        this.cargando.set(false);
      },

      error: () => {
        this.cargando.set(false);
        this.mensajeError.set(
          'No fue posible consultar los usuarios.'
        );
      }

    });

  }

  // ==========================================
  // 4. ESTADÍSTICAS
  // ==========================================

  celadores = computed(() =>
    this.usuarios().filter(usuario =>
      usuario.tipoUsuario.toLowerCase() === 'celador'
    )
  );

  totalCeladores = computed(() =>
    this.celadores().length
  );

  totalActivos = computed(() =>
    this.celadores().filter(usuario =>
      usuario.estadoUsuario.toLowerCase() === 'activo'
    ).length
  );

  totalProvisionales = computed(() =>
    this.celadores().filter(usuario =>
      usuario.estadoUsuario.toLowerCase() === 'pendiente'
    ).length
  );

  // ==========================================
  // 5. FILTROS Y BUSCADOR
  // ==========================================

  usuariosFiltrados = computed(() => {

    let resultado = this.celadores();

    const filtro = this.filtro();
    const texto = this.busqueda().trim().toLowerCase();

    if (filtro === 'activos') {
      resultado = resultado.filter(usuario =>
        usuario.estadoUsuario.toLowerCase() === 'activo'
      );
    }

    if (filtro === 'inactivos') {
      resultado = resultado.filter(usuario =>
        usuario.estadoUsuario.toLowerCase() === 'inactivo'
      );
    }

    if (filtro === 'provisionales') {
      resultado = resultado.filter(usuario =>
        usuario.estadoUsuario.toLowerCase() === 'pendiente'
      );
    }

    if (texto) {
      resultado = resultado.filter(usuario =>
        usuario.nombre.toLowerCase().includes(texto) ||
        (usuario.correo ?? '').toLowerCase().includes(texto) ||
        (usuario.telefono ?? '').includes(texto)
      );
    }

    return resultado;

  });

  seleccionarFiltro(
    filtro: 'todos' | 'activos' | 'inactivos' | 'provisionales'
  ): void {

    this.filtro.set(filtro);

  }

  // ==========================================
  // 6. ABRIR FORMULARIO DE CREACIÓN
  // ==========================================

  abrirFormulario(): void {

    this.usuarioEditando.set(null);

    this.nombre = '';
    this.telefono = '';
    this.correo = '';

    this.mensajeError.set('');
    this.mensajeExito.set('');

    this.formularioAbierto.set(true);

  }

  // ==========================================
  // 7. ABRIR FORMULARIO DE EDICIÓN
  // ==========================================

  editarUsuario(usuario: Usuario): void {

    this.usuarioEditando.set(usuario);

    this.nombre = usuario.nombre;
    this.telefono = usuario.telefono ?? '';
    this.correo = usuario.correo ?? '';

    this.mensajeError.set('');
    this.mensajeExito.set('');

    this.formularioAbierto.set(true);

  }

  cerrarFormulario(): void {

    if (this.guardando()) return;

    this.formularioAbierto.set(false);
    this.usuarioEditando.set(null);

    this.mensajeError.set('');

  }

  // ==========================================
  // 8. CREAR O ACTUALIZAR CELADOR
  // ==========================================

  guardarUsuario(): void {

    if (this.guardando()) return;

    this.mensajeError.set('');
    this.mensajeExito.set('');

    if (!this.nombre.trim()) {
      this.mensajeError.set('El nombre es obligatorio.');
      return;
    }

    if (
      this.nombre.trim().length > 100 ||
      this.telefono.trim().length > 20 ||
      this.correo.trim().length > 100
    ) {
      this.mensajeError.set(
        'Uno de los campos supera la longitud permitida.'
      );
      return;
    }

    const datos: ActualizarUsuarioDTO = {
      nombre: this.nombre.trim(),
      telefono: this.telefono.trim() || null,
      correo: this.correo.trim() || null
    };

    this.guardando.set(true);

    const usuario = this.usuarioEditando();

    // Si existe un usuario seleccionado, actualizar.
    // De lo contrario, crear un nuevo celador.

    const peticion = usuario
      ? this.usuarioService.actualizarUsuario(
          usuario.idUsuario,
          datos
        )
      : this.usuarioService.crearUsuario({
          ...datos,
          tipoUsuario: 'celador'
        });

    peticion.subscribe({

      next: () => {

        this.guardando.set(false);

        this.cerrarFormulario();

        this.mensajeExito.set(
          usuario
            ? 'Celador actualizado correctamente.'
            : 'Celador registrado correctamente.'
        );

        this.cargarUsuarios();

      },

      error: (error) => {

        this.guardando.set(false);

        this.mensajeError.set(
          error.error?.mensaje ||
          'No fue posible guardar el celador.'
        );

      }

    });

  }

  // ==========================================
  // 9. APROBAR CELADOR PROVISIONAL
  // ==========================================

  aprobarCelador(usuario: Usuario): void {

    if (this.guardando()) return;

    if (!confirm(`¿Aprobar a ${usuario.nombre}?`)) return;

    this.guardando.set(true);
    this.mensajeError.set('');
    this.mensajeExito.set('');

    this.usuarioService
      .aprobarCelador(usuario.idUsuario)
      .subscribe({

        next: () => {

          this.guardando.set(false);

          this.mensajeExito.set(
            'Celador aprobado correctamente.'
          );

          this.cargarUsuarios();

        },

        error: () => {

          this.guardando.set(false);

          this.mensajeError.set(
            'No fue posible aprobar el celador.'
          );

        }

      });

  }

  // ==========================================
  // 10. DESHABILITAR CELADOR
  // ==========================================

  deshabilitarCelador(usuario: Usuario): void {

    if (this.guardando()) return;

    if (!confirm(`¿Deshabilitar a ${usuario.nombre}?`)) return;

    this.guardando.set(true);
    this.mensajeError.set('');
    this.mensajeExito.set('');

    this.usuarioService
      .deshabilitarCelador(usuario.idUsuario)
      .subscribe({

        next: () => {

          this.guardando.set(false);

          this.mensajeExito.set(
            'Celador deshabilitado correctamente.'
          );

          this.cargarUsuarios();

        },

        error: (error) => {

          this.guardando.set(false);

          this.mensajeError.set(
            error.error?.mensaje ||
            'No fue posible deshabilitar el celador.'
          );

        }

      });

  }

  // ==========================================
  // 11. HABILITAR CELADOR
  // ==========================================

  habilitarCelador(usuario: Usuario): void {

    if (this.guardando()) return;

    if (!confirm(`¿Habilitar a ${usuario.nombre}?`)) return;

    this.guardando.set(true);
    this.mensajeError.set('');
    this.mensajeExito.set('');

    this.usuarioService
      .habilitarCelador(usuario.idUsuario)
      .subscribe({

        next: () => {

          this.guardando.set(false);

          this.mensajeExito.set(
            'Celador habilitado correctamente.'
          );

          this.cargarUsuarios();

        },

        error: (error) => {

          this.guardando.set(false);

          this.mensajeError.set(
            error.error?.mensaje ||
            'No fue posible habilitar el celador.'
          );

        }

      });

  }

  // ==========================================
  // 12. CERRAR SESIÓN ADMINISTRATIVA
  // ==========================================

  cerrarSesion(): void {

    if (this.cerrandoSesion()) return;

    this.cerrandoSesion.set(true);

    this.auth.cerrarSesion().subscribe({

      next: () => {

        this.cerrandoSesion.set(false);

        this.router.navigate(['/admin/login']);

      },

      error: () => {

        this.cerrandoSesion.set(false);

        alert('No fue posible cerrar la sesión.');

      }

    });

  }

}