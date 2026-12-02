import {
  Component,
  signal,
  computed,
  inject,
  OnInit
} from '@angular/core';

import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { Historial as HistorialService } from '../../services/historial';
import { RegistroHistorial } from '../../models/historial.model';

@Component({
  selector: 'app-historial',
  imports: [DatePipe, FormsModule],
  templateUrl: './historial.html',
  styleUrl: './historial.css'
})
export class Historial implements OnInit {

  private historialService = inject(HistorialService);

  // Datos del backend.
  registros = signal<RegistroHistorial[]>([]);

  cargando = signal(false);
  mensajeError = signal('');

  // Filtros de búsqueda.
  periodo = signal<
    'hoy' | 'semana' | 'mes' | 'personalizado'
  >('hoy');

  fechaDesde = signal('');
  fechaHasta = signal('');
  apartamento = signal('');
  tipoEnvio = signal('');
  estado = signal('');
  celador = signal('');

  // Paginación.
  paginaActual = signal(1);
  cantidadPorPagina = signal(10);

  // Ventana de detalles.
  detalleAbierto = signal(false);
  registroSeleccionado = signal<RegistroHistorial | null>(null);

  ngOnInit(): void {
    this.cargarHistorial();
  }

  // Consultar registros desde Spring Boot.
  cargarHistorial(): void {

    this.cargando.set(true);
    this.mensajeError.set('');
    this.paginaActual.set(1);

    this.historialService.obtenerHistorial().subscribe({

      next: (datos) => {

        const ordenados = [...datos].sort((a, b) =>
          new Date(b.fechaRecibido).getTime() -
          new Date(a.fechaRecibido).getTime()
        );

        this.registros.set(ordenados);
        this.cargando.set(false);

      },

      error: () => {

        this.cargando.set(false);
        this.mensajeError.set(
          'No fue posible consultar el historial.'
        );

      }

    });

  }

  // Obtener los celadores presentes en el historial.
  celadores = computed(() => {

    const nombres = new Set<string>();

    for (const registro of this.registros()) {

      if (registro.nombreCeladorRecibido) {
        nombres.add(registro.nombreCeladorRecibido);
      }

      if (registro.nombreCeladorEntrega) {
        nombres.add(registro.nombreCeladorEntrega);
      }

    }

    return [...nombres].sort();

  });

  seleccionarPeriodo(
    periodo: 'hoy' | 'semana' | 'mes' | 'personalizado'
  ): void {

    this.periodo.set(periodo);
    this.paginaActual.set(1);

  }

  // Validar fechas.
  rangoInvalido = computed(() =>

    this.periodo() === 'personalizado' &&
    !!this.fechaDesde() &&
    !!this.fechaHasta() &&
    this.fechaDesde() > this.fechaHasta()

  );

  // Aplicar todos los filtros.
  registrosFiltrados = computed(() => {

    if (this.rangoInvalido()) {
      return [];
    }

    const inicio = new Date();
    inicio.setHours(0, 0, 0, 0);

    const fin = new Date();
    fin.setHours(23, 59, 59, 999);

    if (this.periodo() === 'semana') {

      inicio.setDate(
        inicio.getDate() - ((inicio.getDay() + 6) % 7)
      );

    }

    if (this.periodo() === 'mes') {
      inicio.setDate(1);
    }

    return this.registros().filter(registro => {

      const fecha = new Date(registro.fechaRecibido);

      const fechaTexto = registro.fechaRecibido.slice(0, 10);

      const coincideFecha =
        this.periodo() === 'personalizado'

          ? (!this.fechaDesde() ||
             fechaTexto >= this.fechaDesde()) &&
            (!this.fechaHasta() ||
             fechaTexto <= this.fechaHasta())

          : fecha >= inicio && fecha <= fin;

      const coincideApartamento =
        !this.apartamento() ||
        registro.codigoApto.includes(
          this.apartamento().trim()
        );

      const tipo = registro.tipoRegistro.toLowerCase();

      const modalidad =
        (registro.modalidad || '').toLowerCase();

      const coincideTipo =
        !this.tipoEnvio() ||

        (this.tipoEnvio() === 'paquete' &&
         tipo === 'paquete') ||

        (this.tipoEnvio() === 'correspondencia' &&
         tipo === 'correspondencia') ||

        (this.tipoEnvio() === 'masiva' &&
         tipo === 'correspondencia' &&
         modalidad === 'masiva');

      const coincideEstado =
        !this.estado() ||
        registro.estado.toLowerCase() === this.estado();

      const coincideCelador =
        !this.celador() ||
        registro.nombreCeladorRecibido === this.celador() ||
        registro.nombreCeladorEntrega === this.celador();

      return coincideFecha &&
             coincideApartamento &&
             coincideTipo &&
             coincideEstado &&
             coincideCelador;

    });

  });

  // Total de resultados.
  totalRegistros = computed(() =>
    this.registrosFiltrados().length
  );

  totalPaginas = computed(() =>

    Math.max(
      1,
      Math.ceil(
        this.totalRegistros() / this.cantidadPorPagina()
      )
    )

  );

  // Registros correspondientes a la página actual.
  registrosPaginados = computed(() => {

    const inicio =
      (this.paginaActual() - 1) * this.cantidadPorPagina();

    return this.registrosFiltrados().slice(
      inicio,
      inicio + this.cantidadPorPagina()
    );

  });

  cambiarCantidad(cantidad: string): void {

    this.cantidadPorPagina.set(Number(cantidad));
    this.paginaActual.set(1);

  }

  paginaAnterior(): void {

    if (this.paginaActual() > 1) {
      this.paginaActual.update(pagina => pagina - 1);
    }

  }

  paginaSiguiente(): void {

    if (this.paginaActual() < this.totalPaginas()) {
      this.paginaActual.update(pagina => pagina + 1);
    }

  }

  reiniciarPagina(): void {
    this.paginaActual.set(1);
  }

  // Restablecer los filtros.
  limpiarFiltros(): void {

    this.periodo.set('hoy');
    this.fechaDesde.set('');
    this.fechaHasta.set('');
    this.apartamento.set('');
    this.tipoEnvio.set('');
    this.estado.set('');
    this.celador.set('');
    this.paginaActual.set(1);

  }

  // Mostrar información del registro seleccionado.
  abrirDetalle(registro: RegistroHistorial): void {

    this.registroSeleccionado.set(registro);
    this.detalleAbierto.set(true);

  }

  cerrarDetalle(): void {

    this.detalleAbierto.set(false);
    this.registroSeleccionado.set(null);

  }

}