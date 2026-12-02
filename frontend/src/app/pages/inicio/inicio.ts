import {
  Component,
  inject,
  signal,
  OnInit
} from '@angular/core';

import { DatePipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';

import { Historial } from '../../services/historial';
import { RegistroHistorial } from '../../models/historial.model';

// Estructura de las estadísticas del backend.
interface EstadisticasInicio {

  totalRecibidos: number;
  totalPendientes: number;
  totalEntregados: number;

  totalPaquetes: number;
  paquetesPendientes: number;
  paquetesEntregados: number;

  totalCorrespondencia: number;
  correspondenciaPendiente: number;
  correspondenciaEntregada: number;

}

@Component({
  imports: [DatePipe],
  selector: 'app-inicio',
  styleUrl: './inicio.css',
  templateUrl: './inicio.html'
})
export class Inicio implements OnInit {

  // Servicios.
  private http = inject(HttpClient);
  private historialService = inject(Historial);

  // Endpoint de estadísticas.
  private apiUrl = '/api/v1/inicio/estadisticas';

  // Estados de las estadísticas.
  cargando = signal(false);
  mensajeError = signal('');

  // Estados de los registros recientes.
  cargandoRegistros = signal(false);
  errorRegistros = signal('');

  // Información del dashboard.
  estadisticas = signal<EstadisticasInicio | null>(null);

  registrosRecientes = signal<RegistroHistorial[]>([]);

  // Consultar información al ingresar al módulo.
  ngOnInit(): void {

    this.actualizarDashboard();

  }

  // Actualizar todo el dashboard.
  actualizarDashboard(): void {

    this.cargarEstadisticas();
    this.cargarRegistrosRecientes();

  }

  // Obtener estadísticas reales.
  cargarEstadisticas(): void {

    this.cargando.set(true);
    this.mensajeError.set('');

    this.http.get<EstadisticasInicio>(this.apiUrl)
      .subscribe({

        next: (datos) => {

          this.estadisticas.set(datos);
          this.cargando.set(false);

        },

        error: () => {

          this.cargando.set(false);

          this.mensajeError.set(
            'No fue posible consultar las estadísticas.'
          );

        }

      });

  }

  // Obtener los registros recientes.
  cargarRegistrosRecientes(): void {

    this.cargandoRegistros.set(true);
    this.errorRegistros.set('');

    this.historialService.obtenerHistorial()
      .subscribe({

        next: (datos) => {

          // Ordenar del más reciente al más antiguo.
          const ordenados = [...datos].sort((a, b) =>

            new Date(b.fechaRecibido).getTime() -
            new Date(a.fechaRecibido).getTime()

          );

          // Mostrar únicamente los últimos 10 registros.
          this.registrosRecientes.set(
            ordenados.slice(0, 10)
          );

          this.cargandoRegistros.set(false);

        },

        error: () => {

          this.cargandoRegistros.set(false);

          this.errorRegistros.set(
            'No fue posible consultar los registros recientes.'
          );

        }

      });

  }

}