import { Routes } from '@angular/router';
import { authGuard, guestGuard, homeRedirect } from './services/auth.guards';

// Chaque page est chargée à la demande (loadComponent) : chargement initial léger.
// Les droits fins (ADMIN / USER) sont vérifiés par les micro-services ; le front masque
// simplement les boutons qu'un USER ne peut pas utiliser.
export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () => import('./login/login').then((m) => m.Login),
    canActivate: [guestGuard],
    title: 'Connexion · E-Commerce',
  },
  {
    path: 'dashboard',
    loadComponent: () => import('./dashboard/dashboard').then((m) => m.Dashboard),
    canActivate: [authGuard],
    title: 'Temps réel · E-Commerce',
  },
  {
    path: 'orders',
    loadComponent: () => import('./orders/orders').then((m) => m.Orders),
    canActivate: [authGuard],
    title: 'Commandes · E-Commerce',
  },
  {
    path: 'orders/:id',
    loadComponent: () => import('./order-details/order-details').then((m) => m.OrderDetails),
    canActivate: [authGuard],
    title: 'Commande · E-Commerce',
  },
  {
    path: 'products',
    loadComponent: () => import('./products/products').then((m) => m.Products),
    canActivate: [authGuard],
    title: 'Produits · E-Commerce',
  },
  {
    path: 'customers',
    loadComponent: () => import('./customers/customers').then((m) => m.Customers),
    canActivate: [authGuard],
    title: 'Clients · E-Commerce',
  },
  { path: '', pathMatch: 'full', canActivate: [homeRedirect], children: [] },
  { path: '**', redirectTo: '' },
];
