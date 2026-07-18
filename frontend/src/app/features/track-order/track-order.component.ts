import { CommonModule } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { OrderService } from '../../core/services/order.service';
import { OrderDetail } from '../../shared/models';

@Component({
  selector: 'app-track-order',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatButtonModule, MatIconModule, MatFormFieldModule, MatInputModule],
  templateUrl: './track-order.component.html',
  styleUrl: './track-order.component.scss',
})
export class TrackOrderComponent {
  private readonly fb = inject(FormBuilder);
  private readonly orderService = inject(OrderService);

  readonly order = signal<OrderDetail | null>(null);
  readonly searching = signal(false);
  readonly notFound = signal(false);

  readonly form = this.fb.group({
    orderNumber: ['', Validators.required],
    phone: ['', [Validators.required, Validators.pattern(/^[6-9]\d{9}$/)]],
  });

  search(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.searching.set(true);
    this.notFound.set(false);
    const value = this.form.getRawValue();
    this.orderService.track(value.orderNumber!, value.phone!).subscribe({
      next: (order) => {
        this.order.set(order);
        this.searching.set(false);
      },
      error: () => {
        this.notFound.set(true);
        this.order.set(null);
        this.searching.set(false);
      },
    });
  }
}
