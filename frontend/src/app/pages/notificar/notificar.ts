import { Component, signal } from '@angular/core';

@Component({
  selector: 'app-notificar',
  imports: [],
  templateUrl: './notificar.html',
  styleUrl: './notificar.css'
})
export class Notificar {

  // Pestaña seleccionada inicialmente.
  tipoEnvio = signal<'paquete' | 'correspondencia'>('paquete');

  // Modalidad de correspondencia.
  tipoCorrespondencia = signal<'individual' | 'masiva'>('individual');

  // Cambiar entre paquete y correspondencia.
  seleccionarEnvio(tipo: 'paquete' | 'correspondencia'): void {
    this.tipoEnvio.set(tipo);
  }

  // Cambiar entre correspondencia individual y masiva.
  seleccionarCorrespondencia(tipo: 'individual' | 'masiva'): void {
    this.tipoCorrespondencia.set(tipo);
  }

}