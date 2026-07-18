import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ConfirmDialogService } from '../../../core/services/confirm-dialog.service';
import { OrderService } from '../../../core/services/order.service';
import { ToastService } from '../../../core/services/toast.service';
import { OrderDetail, OrderItem, ReturnRequestType } from '../../../shared/models';

@Component({
  selector: 'app-order-detail',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule, RouterLink,
    MatButtonModule, MatIconModule, MatFormFieldModule, MatSelectModule, MatInputModule,
  ],
  templateUrl: './order-detail.component.html',
  styleUrl: './order-detail.component.scss',
})
export class OrderDetailComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly orderService = inject(OrderService);
  private readonly toast = inject(ToastService);
  private readonly confirmDialog = inject(ConfirmDialogService);
  private readonly fb = inject(FormBuilder);

  readonly order = signal<OrderDetail | null>(null);
  readonly loading = signal(true);
  readonly cancelling = signal(false);
  readonly returnItemId = signal<number | null>(null);

  readonly cancellableStatuses = ['PLACED', 'CONFIRMED', 'PROCESSING'];

  readonly returnForm = this.fb.group({
    requestType: ['RETURN' as ReturnRequestType, Validators.required],
    reason: ['', Validators.required],
    comments: [''],
  });

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.load(id);
  }

  private load(id: number): void {
    this.loading.set(true);
    this.orderService.getMyOrder(id).subscribe({
      next: (order) => {
        this.order.set(order);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  cancelOrder(): void {
    const order = this.order();
    if (!order) return;

    this.confirmDialog.confirm({
      title: 'Cancel Order',
      message: 'Are you sure you want to cancel this order? This cannot be undone.',
      confirmLabel: 'Yes, Cancel Order',
      danger: true,
    }).subscribe((confirmed) => {
      if (!confirmed) return;
      this.cancelling.set(true);
      this.orderService.cancel(order.id, 'Cancelled by customer').subscribe({
        next: (updated) => {
          this.order.set(updated);
          this.toast.success('Order cancelled successfully');
          this.cancelling.set(false);
        },
        error: () => this.cancelling.set(false),
      });
    });
  }

  downloadInvoice(): void {
    const order = this.order();
    if (!order) return;
    this.orderService.downloadInvoice(order.id).subscribe((blob) => {
      const url = window.URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = `invoice-${order.orderNumber}.pdf`;
      link.click();
      window.URL.revokeObjectURL(url);
    });
  }

  openReturnForm(item: OrderItem): void {
    this.returnItemId.set(item.id);
    this.returnForm.reset({ requestType: 'RETURN', reason: '', comments: '' });
  }

  submitReturnRequest(): void {
    const itemId = this.returnItemId();
    if (!itemId || this.returnForm.invalid) {
      this.returnForm.markAllAsTouched();
      return;
    }
    const value = this.returnForm.getRawValue();
    this.orderService.requestReturn({
      orderItemId: itemId,
      requestType: value.requestType!,
      reason: value.reason!,
      comments: value.comments || undefined,
    }).subscribe(() => {
      this.toast.success('Return/exchange request submitted successfully');
      this.returnItemId.set(null);
    });
  }
}
