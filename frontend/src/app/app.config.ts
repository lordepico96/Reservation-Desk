import {
  ApplicationConfig,
  provideBrowserGlobalErrorListeners
} from '@angular/core';

import { provideRouter } from '@angular/router';

import {
  provideHttpClient,
  withXsrfConfiguration,
  withInterceptors
} from '@angular/common/http';

import { routes } from './app.routes';

import {
  dispositivoInterceptor
} from './core/interceptors/dispositivo-interceptor';

export const appConfig: ApplicationConfig = {

  providers: [

    // Configuración de las comunicaciones HTTP.
    provideHttpClient(

      // Mantener la protección CSRF.
      withXsrfConfiguration({
        cookieName: 'XSRF-TOKEN',
        headerName: 'X-XSRF-TOKEN'
      }),

      // Activar el interceptor de dispositivos.
      withInterceptors([dispositivoInterceptor])

    ),

    provideBrowserGlobalErrorListeners(),

    provideRouter(routes)

  ]

};