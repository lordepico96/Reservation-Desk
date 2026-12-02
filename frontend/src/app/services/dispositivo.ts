import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class Dispositivo {

  private readonly claveId = 'rd_device_id';
  private readonly claveCredencial = 'rd_device_key';

  // 1. Guardar las credenciales del dispositivo.
  guardarCredenciales(
    identificador: string,
    credencial: string
  ): void {

    localStorage.setItem(this.claveId, identificador);
    localStorage.setItem(this.claveCredencial, credencial);

  }

  // 2. Obtener el identificador.
  obtenerIdentificador(): string | null {

    return localStorage.getItem(this.claveId);

  }

  // 3. Obtener la credencial.
  obtenerCredencial(): string | null {

    return localStorage.getItem(this.claveCredencial);

  }

  // 4. Comprobar si existen credenciales guardadas.
  tieneCredenciales(): boolean {

    return Boolean(
      this.obtenerIdentificador() &&
      this.obtenerCredencial()
    );

  }

  // 5. Eliminar las credenciales locales.
  eliminarCredenciales(): void {

    localStorage.removeItem(this.claveId);
    localStorage.removeItem(this.claveCredencial);

  }

}