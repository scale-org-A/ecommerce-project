import { Component, OnInit, signal, ElementRef, ViewChild, inject } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { loadStripe, Stripe, StripeElements, StripeCardElement } from '@stripe/stripe-js';
import { firstValueFrom } from 'rxjs';
import { CartService } from '../../core/services/cart.service';
import { PaymentService } from '../../core/services/payment.service';
import { ToastService } from '../../core/services/toast.service';
import { CartDTO, CartItemDTO } from '../../shared/models/cart.model';

const STRIPE_PUBLIC_KEY = 'pk_test_51TLS5ODzQxwnblyHAZexhVSEjp3Ks3UVNHA7gPaGBnmgJSnG5motlEt2fQj5Zi0fjvjRF7Cgeaeo14kIUyzC1RtO00nuSKD3mz';

@Component({
  selector: 'app-checkout',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, CommonModule],
  templateUrl: './checkout.html',
  styleUrl: './checkout.css'
})
export class Checkout implements OnInit {
  @ViewChild('cardElement') cardElementRef!: ElementRef<HTMLDivElement>;
  private cartService = inject(CartService);
  private paymentService = inject(PaymentService);
  private toast = inject(ToastService);
  private router = inject(Router);

  step = signal(1);
  loading = signal(false);
  stripeError = signal('');
  checkoutError = signal('');

  cart = signal<CartDTO | null>(null);
  cartLoading = signal(true);

  addressForm: FormGroup;

  private stripe: Stripe | null = null;
  private elements: StripeElements | null = null;
  private cardElement: StripeCardElement | null = null;
  private placeOrderLocked = false;

  readonly paymentLabel = 'Card (Stripe)';

  constructor(private fb: FormBuilder) {
    this.addressForm = this.fb.group({
      firstName: ['', Validators.required],
      lastName:  ['', Validators.required],
      email:     ['', [Validators.required, Validators.email]],
      phone:     ['', Validators.required],
      address:   ['', Validators.required],
      city:      ['', Validators.required],
      country:   ['', Validators.required],
      zipCode:   ['', Validators.required],
    });
  }

  async ngOnInit(): Promise<void> {
    this.stripe = await loadStripe(STRIPE_PUBLIC_KEY);
    this.cartLoading.set(true);
    this.cartService.getCart().subscribe({
      next: (data) => {
        this.cart.set(data);
        this.cartLoading.set(false);
      },
      error: () => {
        this.cartLoading.set(false);
        this.checkoutError.set('Could not load cart.');
      }
    });
  }

  get cartItems(): CartItemDTO[] {
    return this.cart()?.items ?? [];
  }

  get total(): string {
    return (this.cart()?.grandTotal ?? 0).toFixed(2);
  }

  get storeGroups(): { storeId: number; items: CartItemDTO[]; total: number }[] {
    const map = new Map<number, CartItemDTO[]>();
    for (const item of this.cartItems) {
      const list = map.get(item.storeId) ?? [];
      list.push(item);
      map.set(item.storeId, list);
    }
    return Array.from(map.entries()).map(([storeId, items]) => ({
      storeId,
      items,
      total: items.reduce((s, i) => s + i.totalPrice, 0)
    }));
  }

  async nextStep(): Promise<void> {
    if (this.step() === 1 && this.addressForm.invalid) return;
    if (this.step() === 1 && !this.cart()?.items?.length) {
      this.checkoutError.set('Your cart is empty.');
      return;
    }
    this.checkoutError.set('');
    this.step.update((s) => s + 1);

    if (this.step() === 2) {
      setTimeout(() => this.mountStripeCard(), 150);
    }
  }

  private mountStripeCard(): void {
    if (this.cardElement || !this.stripe || !this.cardElementRef?.nativeElement) return;
    this.elements = this.stripe.elements();
    this.cardElement = this.elements.create('card', {
      style: {
        base: {
          color: '#e8f0fe',
          fontFamily: 'Inter, sans-serif',
          fontSize: '16px',
          '::placeholder': { color: '#4a6080' },
          backgroundColor: 'transparent',
        },
        invalid: { color: '#ef4444' },
      },
    });
    this.cardElement.mount(this.cardElementRef.nativeElement);
  }

  prevStep(): void {
    this.step.update((s) => Math.max(1, s - 1));
  }

  async placeOrder(): Promise<void> {
    if (this.placeOrderLocked) return;
    this.placeOrderLocked = true;
    this.loading.set(true);
    this.stripeError.set('');
    this.checkoutError.set('');

    if (!this.stripe || !this.cardElement) {
      this.checkoutError.set('Payment cannot be initiated. Card information is missing.');
      this.loading.set(false);
      this.placeOrderLocked = false;
      return;
    }

    const groups = this.storeGroups;
    if (groups.length === 0) {
      this.checkoutError.set('Your cart is empty.');
      this.loading.set(false);
      this.placeOrderLocked = false;
      return;
    }

    try {
      // One PaymentIntent for the entire cart (backend groups orders by store on confirm).
      const intent = await firstValueFrom(this.paymentService.createPaymentIntent());

      const { error, paymentIntent } = await this.stripe.confirmCardPayment(
        intent.clientSecret,
        { payment_method: { card: this.cardElement! } }
      );

      if (error) {
        this.stripeError.set(error.message ?? 'Card verification failed.');
        return;
      }

      if (!paymentIntent || paymentIntent.status !== 'succeeded') {
        this.stripeError.set('Payment was not completed. Please try again.');
        return;
      }

      await firstValueFrom(this.paymentService.confirmPayment(paymentIntent.id));

      // Refresh cart (backend cleared it on confirm)
      try {
        const fresh = await firstValueFrom(this.cartService.getCart());
        this.cart.set(fresh);
      } catch {
        this.cart.set({ id: 0, userId: 0, items: [], grandTotal: 0 });
      }

      // Success
      const orderCount = groups.length;
      this.toast.success(
        orderCount > 1
          ? `Payment received. ${orderCount} orders have been placed.`
          : 'Payment received. Your order has been placed.'
      );
      await this.router.navigate(['/orders']);

    } catch (e: unknown) {
      const err = e as { error?: { message?: string } };
      this.checkoutError.set(err?.error?.message ?? 'Payment could not be completed.');
    } finally {
      this.loading.set(false);
      this.placeOrderLocked = false;
    }
  }
}
