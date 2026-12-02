import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth-guard';
// Diseño principal.
import { MainLayout } from './layouts/main-layout/main-layout';

// Módulos de portería.
import { Inicio } from './pages/inicio/inicio';
import { Notificar } from './pages/notificar/notificar';
import { Entrega } from './pages/entrega/entrega';
import { Historial } from './pages/historial/historial';
import { Usuario } from './pages/usuario/usuario';

// Módulos del administrador.
import { AdminLogin } from './pages/admin-login/admin-login';
import { AdminPanel } from './pages/admin-panel/admin-panel';

export const routes: Routes = [

  // Rutas independientes del administrador.
  {
    path: 'admin/login',
    component: AdminLogin
  },
  {
  path: 'admin/panel',
  component: AdminPanel,
  canActivate: [authGuard]
},

  // Rutas principales de portería.
  {
    path: '',
    component: MainLayout,
    children: [
      {
  path: '',
  redirectTo: () => {
    return window.innerWidth < 768
      ? 'notificar'
      : 'inicio';
  },
  pathMatch: 'full'
},
      {
        path: 'inicio',
        component: Inicio
      },
      {
        path: 'notificar',
        component: Notificar
      },
      {
        path: 'entrega',
        component: Entrega
      },
      {
        path: 'historial',
        component: Historial
      },
      {
        path: 'usuario',
        component: Usuario
      }
    ]
  },

  // Redireccionar rutas inexistentes.
  {
    path: '**',
    redirectTo: 'inicio'
  }

];