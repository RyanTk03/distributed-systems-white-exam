import { Component, computed, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './services/auth.service';

interface NavItem {
  path: string;
  label: string;
  icon: string;
}

@Component({
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  protected readonly auth = inject(AuthService);

  protected readonly nav: NavItem[] = [
    { path: '/dashboard', label: 'Temps réel', icon: 'bi-activity' },
    { path: '/orders', label: 'Commandes', icon: 'bi-receipt' },
    { path: '/products', label: 'Produits', icon: 'bi-box-seam' },
    { path: '/customers', label: 'Clients', icon: 'bi-people' },
  ];

  protected readonly initials = computed(() => {
    const parts = this.auth.displayName().trim().split(/\s+/);
    return ((parts[0]?.[0] ?? '') + (parts[1]?.[0] ?? '')).toUpperCase() || '?';
  });
}
