import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { errorMessage } from '../shared/ui';

@Component({
  selector: 'app-login',
  imports: [FormsModule],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class Login {
  private auth = inject(AuthService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);

  username = '';
  password = '';
  showPassword = signal(false);
  loading = signal(false);
  error = signal('');
  expired = this.route.snapshot.queryParamMap.has('expired');

  readonly demoAccounts = [
    { label: 'Administrateur', icon: 'bi-shield-lock', username: 'admin', password: 'admin123' },
    { label: 'Utilisateur', icon: 'bi-person', username: 'user', password: '1234' },
  ];

  fill(account: { username: string; password: string }) {
    this.username = account.username;
    this.password = account.password;
    this.error.set('');
  }

  submit() {
    if (!this.username.trim() || !this.password || this.loading()) return;
    this.loading.set(true);
    this.error.set('');
    this.auth.login(this.username.trim(), this.password).subscribe({
      next: () => {
        const redirect = this.route.snapshot.queryParamMap.get('redirect');
        this.router.navigateByUrl(redirect && redirect !== '/login' ? redirect : this.auth.homeUrl());
      },
      error: (err) => {
        this.error.set(errorMessage(err));
        this.loading.set(false);
      },
    });
  }
}
