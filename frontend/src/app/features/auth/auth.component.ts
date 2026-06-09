import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { finalize } from 'rxjs';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-auth',
  imports: [FormsModule],
  templateUrl: './auth.component.html',
  styleUrl: './auth.component.scss'
})
export class AuthComponent {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  protected mode: 'register' | 'login' = 'register';
  protected form = {
    username: '',
    email: '',
    password: ''
  };

  protected isSubmitting = false;
  protected errorMessage = '';
  protected successMessage = '';

  protected register(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (!this.form.username.trim() || !this.form.email.trim() || this.form.password.length < 8) {
      this.errorMessage = 'Bitte Username, E-Mail und ein Passwort mit mindestens 8 Zeichen eingeben.';
      return;
    }

    this.isSubmitting = true;
    this.authService
      .register({
        username: this.form.username.trim(),
        email: this.form.email.trim(),
        password: this.form.password
      })
      .pipe(finalize(() => (this.isSubmitting = false)))
      .subscribe({
        next: () => {
          this.successMessage = 'Registrierung erfolgreich. Du wirst direkt weitergeleitet.';
          void this.router.navigate(['/recipes']);
        },
        error: (error: HttpErrorResponse) => {
          this.errorMessage =
            typeof error.error?.message === 'string'
              ? error.error.message
              : 'Registrierung fehlgeschlagen. Bitte pruefe Backend und Eingaben.';
        }
      });
  }

  protected login(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (!this.form.email.trim() || !this.form.password.trim()) {
      this.errorMessage = 'Bitte E-Mail und Passwort eingeben.';
      return;
    }

    this.isSubmitting = true;
    this.authService
      .login({
        email: this.form.email.trim(),
        password: this.form.password
      })
      .pipe(finalize(() => (this.isSubmitting = false)))
      .subscribe({
        next: () => {
          this.successMessage = 'Login erfolgreich. Du wirst direkt weitergeleitet.';
          void this.router.navigate(['/recipes']);
        },
        error: (error: HttpErrorResponse) => {
          this.errorMessage =
            typeof error.error?.message === 'string'
              ? error.error.message
              : 'Login fehlgeschlagen. Bitte pruefe E-Mail und Passwort.';
        }
      });
  }

  protected submit(): void {
    if (this.mode === 'register') {
      this.register();
      return;
    }

    this.login();
  }

  protected switchMode(mode: 'register' | 'login'): void {
    this.mode = mode;
    this.errorMessage = '';
    this.successMessage = '';
  }
}
