import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Dispositivo } from '../../services/dispositivo';

export const dispositivoInterceptor: HttpInterceptorFn = (req, next) => {

  const dispositivo = inject(Dispositivo);

  // 1. Identificar las rutas de portería.
  const rutasPorteria = [
    '/api/v1/celadores',
    '/api/v1/residentes',
    '/api/v1/envios',
    '/api/v1/correspondencia',
    '/api/v1/entregas',
    '/api/v1/notificaciones',
    '/api/v1/historial',
    '/api/v1/inicio'
  ];

  const ruta = req.url.split('?')[0];

  const esRutaPorteria = rutasPorteria.some(
    prefijo => ruta === prefijo ||
    ruta.startsWith(prefijo + '/')
  );

  // 2. No modificar solicitudes administrativas.
  if (!esRutaPorteria) {
    return next(req);
  }

  // 3. Recuperar las credenciales del dispositivo.
  const identificador = dispositivo.obtenerIdentificador();
  const credencial = dispositivo.obtenerCredencial();

  // 4. Comprobar si existen credenciales.
  if (!identificador || !credencial) {
    return next(req);
  }

  // 5. Agregar los encabezados requeridos por Spring Boot.
  const solicitudAutorizada = req.clone({
    setHeaders: {
      'X-Device-ID': identificador,
      'X-Device-Key': credencial
    }
  });

  // 6. Enviar la solicitud al backend.
  return next(solicitudAutorizada);

};