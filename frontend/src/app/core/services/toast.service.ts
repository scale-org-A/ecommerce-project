import { DOCUMENT } from '@angular/common';
import { Injectable, inject } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class ToastService {
  private readonly document = inject(DOCUMENT);

  success(message: string, durationMs = 4500): void {
    const body = this.document.body;
    const el = this.document.createElement('div');
    el.className = 'app-toast app-toast-success';
    el.setAttribute('role', 'status');
    el.setAttribute('aria-live', 'polite');
    el.textContent = message;
    body.appendChild(el);
    requestAnimationFrame(() => el.classList.add('app-toast--visible'));
    setTimeout(() => {
      el.classList.remove('app-toast--visible');
      setTimeout(() => el.remove(), 300);
    }, durationMs);
  }
}
