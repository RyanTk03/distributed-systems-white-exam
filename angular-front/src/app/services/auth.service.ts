import { computed, inject, Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { map, Observable, tap } from 'rxjs';
import { AuthUser, LoginResponse } from '../model/models';
import { AUTH_SERVICE_URL } from './api.config';

const TOKEN_KEY = 'ecom.token';
const USER_KEY = 'ecom.user';

/**
 * Connexion / déconnexion et utilisateur courant.
 * Le token JWT est conservé dans le localStorage pour survivre à un rechargement de page.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);

  private readonly _token = signal<string | null>(storageGet(TOKEN_KEY));
  private readonly _user = signal<AuthUser | null>(parseJson(storageGet(USER_KEY)));

  readonly token = this._token.asReadonly();
  readonly user = this._user.asReadonly();
  readonly isLoggedIn = computed(() => !!this._token() && !!this._user());
  readonly isAdmin = computed(() => this._user()?.role === 'ADMIN');
  readonly displayName = computed(() => this._user()?.fullName || this._user()?.username || '');

  constructor() {
    // Token expiré au rechargement de la page : on repart déconnecté
    const token = this._token();
    if (token && isExpired(token)) this.clear();
  }

  login(username: string, password: string): Observable<AuthUser> {
    return this.http.post<LoginResponse>(`${AUTH_SERVICE_URL}/auth/login`, { username, password }).pipe(
      tap((res) => {
        storageSet(TOKEN_KEY, res.accessToken);
        storageSet(USER_KEY, JSON.stringify(res.user));
        this._token.set(res.accessToken);
        this._user.set(res.user);
      }),
      map((res) => res.user),
    );
  }

  /** JWT sans état : se déconnecter = oublier le token côté navigateur. */
  logout(expired = false) {
    this.clear();
    this.router.navigate(['/login'], { queryParams: expired ? { expired: 1 } : {} });
  }

  homeUrl(): string {
    return '/dashboard';
  }

  private clear() {
    storageRemove(TOKEN_KEY);
    storageRemove(USER_KEY);
    this._token.set(null);
    this._user.set(null);
  }
}

/** Lit la date d'expiration ("exp") dans la partie centrale du JWT. */
function isExpired(token: string): boolean {
  try {
    const payload = JSON.parse(atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')));
    return typeof payload.exp === 'number' && payload.exp * 1000 < Date.now();
  } catch {
    return true;
  }
}

// Le localStorage peut être indisponible (navigation privée, stockage bloqué)
function storageGet(key: string): string | null {
  try {
    return localStorage.getItem(key);
  } catch {
    return null;
  }
}

function storageSet(key: string, value: string) {
  try {
    localStorage.setItem(key, value);
  } catch {
    /* session uniquement en mémoire */
  }
}

function storageRemove(key: string) {
  try {
    localStorage.removeItem(key);
  } catch {
    /* rien à faire */
  }
}

function parseJson<T>(value: string | null): T | null {
  try {
    return value ? (JSON.parse(value) as T) : null;
  } catch {
    return null;
  }
}
