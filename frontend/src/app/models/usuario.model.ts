// Datos del usuario recibidos desde Spring Boot.
export interface Usuario {
  idUsuario: number;
  nombre: string;
  telefono: string | null;
  correo: string | null;
  tipoUsuario: string;
  estadoUsuario: string;
}

// Crear un celador desde administración.
export interface CrearUsuarioDTO {
  nombre: string;
  telefono?: string | null;
  correo?: string | null;
  tipoUsuario: string;
}

// Actualizar los datos de un celador.
export interface ActualizarUsuarioDTO {
  nombre: string;
  telefono?: string | null;
  correo?: string | null;
}

// Registrar un celador provisional.
export interface RegistroCeladorDTO {
  nombre: string;
  telefono?: string | null;
  correo?: string | null;
}