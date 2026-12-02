import {
  Component,
  signal,
  inject,
  OnInit
} from '@angular/core';

import {
  RouterOutlet,
  RouterLink,
  RouterLinkActive
} from '@angular/router';

import { SeleccionCelador } from '../../services/seleccion-celador';

@Component({
  selector: 'app-main-layout',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './main-layout.html',
  styleUrl: './main-layout.css'
})
export class MainLayout implements OnInit {

  // Servicio global de selección de celadores.
  private seleccionService = inject(SeleccionCelador);

  // Estado inicial del menú.
  menuAbierto = signal(true);

  // Información global del celador.
  turnoActual = this.seleccionService.turnoActual;

  turnoActivo = this.seleccionService.turnoActivo;

  tiempoRestante = this.seleccionService.tiempoRestante;

  // Recuperar el turno al iniciar la aplicación.
  ngOnInit(): void {

    this.seleccionService.obtenerActual().subscribe({

      next: (turno) => {

        this.seleccionService.establecerTurno(turno);

      },

      error: () => {

        this.turnoActual.set(null);

        this.seleccionService.actualizarTemporizador();

      }

    });

  }

  // Permite ocultar o mostrar el menú lateral.
  alternarMenu(): void {

    this.menuAbierto.update(estado => !estado);

  }

}