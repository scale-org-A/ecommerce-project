import { Component, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { finalize, take } from 'rxjs/operators';
import { AuthService } from '../../../core/services/auth';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './register.html',
  styleUrl: './register.css'
})
export class Register {
  registerForm: FormGroup;
  /** Signal: hata / finalize sonrası şablonun güvenilir güncellenmesi için */
  loading = signal(false);
  errorMessage = signal('');
  /** Aynı event döngüsünde çift tıklama / çift ngSubmit — loading() güncellenmeden önce ikinci isteği keser */
  private registerInFlight = false;

  constructor(private fb: FormBuilder, private authService: AuthService, private router: Router) {
    this.registerForm = this.fb.group({
      firstName: ['', Validators.required],
      lastName: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(6)]],
      gender: [''],
    });
  }

  onSubmit(): void {
    if (this.registerForm.invalid) return;
    if (this.registerInFlight || this.loading()) {
      return;
    }
    this.registerInFlight = true;
    this.errorMessage.set('');
    this.loading.set(true);

    this.authService
      .register({
        ...this.registerForm.value,
        role: 'INDIVIDUAL',
      })
      .pipe(
        take(1),
        finalize(() => {
          this.loading.set(false);
          this.registerInFlight = false;
        })
      )
      .subscribe({
        next: () => this.router.navigate(['/']),
        error: (err: unknown) => {
          this.errorMessage.set(extractApiErrorMessage(err));
        },
      });
  }
}

function extractApiErrorMessage(err: unknown): string {
  if (err instanceof HttpErrorResponse) {
    const body = err.error;
    if (typeof body === 'string' && body.trim()) {
      return body;
    }
    if (body && typeof body === 'object' && 'message' in body) {
      const m = (body as { message?: unknown }).message;
      if (typeof m === 'string' && m.trim()) {
        return m;
      }
    }
    if (err.message) {
      return err.message;
    }
  }
  return 'Registration failed.';
}
