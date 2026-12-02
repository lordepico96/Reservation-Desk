import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { map, catchError, of } from 'rxjs';
import { Auth } from '../../services/auth';

export const authGuard: CanActivateFn = () => {

  // Servicios necesarios.
  const auth = inject(Auth);
  const router = inject(Router);

  // Consultar la sesión directamente en Spring Boot.
  return auth.obtenerAdministradorActual().pipe(

    // Si existe una sesión válida, permitir el acceso.
    map(() => true),

    // Si no existe una sesión válida, regresar al login.
    catchError(() => {
      return of(
        router.createUrlTree(['/admin/login'])
      );
    })

  );

};