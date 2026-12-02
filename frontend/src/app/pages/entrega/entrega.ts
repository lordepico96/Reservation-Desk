import { Component, signal } from '@angular/core';

@Component({
  selector: 'app-entrega',
  imports: [],
  templateUrl: './entrega.html',
  styleUrl: './entrega.css'
})
export class Entrega {

  // Tipo de envío seleccionado.
  tipoEnvio = signal<'paquete' | 'correspondencia'>('paquete');

  // Método de entrega del paquete.
  metodoEntrega = signal<'qr' | 'manual'>('qr');

  // Cambiar entre paquete y correspondencia.
  seleccionarEnvio(tipo: 'paquete' | 'correspondencia'): void {
    this.tipoEnvio.set(tipo);
  }

  // Cambiar entre lectura QR y búsqueda manual.
  seleccionarMetodo(metodo: 'qr' | 'manual'): void {
    this.metodoEntrega.set(metodo);
  }

}