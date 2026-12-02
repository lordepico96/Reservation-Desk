import { Injectable, inject, signal, computed } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { switchMap } from 'rxjs';
import { Auth } from './auth';

// Datos de los celadores disponibles.
export interface CeladorDisponible {
  idUsuario: number;
  nombre: string;
}

// Datos del turno vigente.
export interface TurnoCelador {
  idUsuario: number;
  nombre: string;
  venceEn: string;
}

// Respuesta al seleccionar un celador.
export interface RespuestaSeleccion {
  mensaje: string;
  idUsuario: number;
  venceEn: string;
}

@Injectable({
  providedIn: 'root'
})
export class SeleccionCelador {

  private http = inject(HttpClient);
  private auth = inject(Auth);

  private apiUrl = '/api/v1/celadores';
  // ==========================================
  // ESTADO GLOBAL DEL TURNO
  // ==========================================

  turnoActual = signal<TurnoCelador | null>(null);

  segundosRestantes = signal(0);

  turnoActivo = computed(() =>
    this.turnoActual() !== null &&
    this.segundosRestantes() > 0
  );

  tiempoRestante = computed(() => {

    const total = this.segundosRestantes();

    const horas = Math.floor(total / 3600);
    const minutos = Math.floor((total % 3600) / 60);
    const segundos = total % 60;

    return [horas, minutos, segundos]
      .map(valor => String(valor).padStart(2, '0'))
      .join(':');

  });

    // ==========================================
  // TEMPORIZADOR GLOBAL
  // ==========================================

  private temporizador: ReturnType<typeof setInterval> | null = null;

  // Guardar el turno del celador.
  establecerTurno(turno: TurnoCelador): void {

    this.turnoActual.set(turno);

    this.iniciarTemporizador();

  }

  // Iniciar la cuenta regresiva.
  iniciarTemporizador(): void {

    this.detenerTemporizador();

    this.actualizarTemporizador();

    if (!this.turnoActual()) return;

    this.temporizador = setInterval(() => {

      this.actualizarTemporizador();

    }, 1000);

  }

  // Calcular el tiempo restante.
  actualizarTemporizador(): void {

    const turno = this.turnoActual();

    if (!turno) {

      this.finalizarTurno();
      return;

    }

    const vencimiento = new Date(turno.venceEn).getTime();

    if (!Number.isFinite(vencimiento)) {

      this.finalizarTurno();
      return;

    }

    const diferencia = vencimiento - Date.now();

    const segundos = Math.max(
      0,
      Math.ceil(diferencia / 1000)
    );

    this.segundosRestantes.set(segundos);

    if (segundos === 0) {

      this.finalizarTurno();

    }

  }

  // Detener la cuenta regresiva.
  private detenerTemporizador(): void {

    if (this.temporizador !== null) {

      clearInterval(this.temporizador);

      this.temporizador = null;

    }

  }

  // Limpiar el turno vencido o inválido.
  private finalizarTurno(): void {

    this.detenerTemporizador();

    this.turnoActual.set(null);

    this.segundosRestantes.set(0);

  }
  // ==========================================
  // 1. LISTAR CELADORES DISPONIBLES
  // ==========================================

  listarDisponibles() {

    return this.http.get<CeladorDisponible[]>(
      `${this.apiUrl}/disponibles`
    );

  }

  // ==========================================
  // 2. CONSULTAR TURNO ACTUAL
  // ==========================================

  obtenerActual() {

    return this.http.get<TurnoCelador>(
      `${this.apiUrl}/actual`
    );

  }

  // ==========================================
  // 3. SELECCIONAR O REEMPLAZAR CELADOR
  // ==========================================

  seleccionarCelador(idUsuario: number) {

    return this.auth.obtenerCsrf().pipe(

      switchMap(() =>
        this.http.post<RespuestaSeleccion>(
          `${this.apiUrl}/seleccionar`,
          { idUsuario }
        )
      )

    );

  }

}