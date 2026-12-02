export interface RegistroHistorial {
  idRegistro: number;
  tipoRegistro: string;
  tipoCorrespondencia: string | null;
  modalidad: string;
  idResidente: number;
  nombreResidente: string;
  codigoApto: string;
  fechaRecibido: string;
  idUsuarioRecibido: number;
  nombreCeladorRecibido: string;
  estado: string;
  idEntrega: number | null;
  fechaEntrega: string | null;
  idUsuarioEntrega: number | null;
  nombreCeladorEntrega: string | null;
  metodoEntrega: string | null;
  estadoNotificacion: string | null;
  fechaNotificacion: string | null;
}