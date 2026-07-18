import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { OrderAdminService } from '../../../core/services/admin/order-admin.service';
import { ToastService } from '../../../core/services/toast.service';
import { OrderDetail, OrderStatus } from '../../../shared/models';

const ORDER_STATUSES: OrderStatus[] = [
  'PLACED', 'CONFIRMED', 'PROCESSING', 'SHIPPED', 'OUT_FOR_DELIVERY', 'DELIVERED', 'CANCELLED', 'RETURNED', 'EXCHANGED',
];

@Component({
  selector: 'app-order-detail-admin',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink, MatButtonModule, MatIconModule, MatFormFieldModule, MatInputModule, MatSelectModule],
  templateUrl: './order-detail-admin.component.html',
  styleUrl: './order-detail-admin.component.scss',
})
export class OrderDetailAdminComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly orderService = inject(OrderAdminService);
  private readonly toast = inject(ToastService);
  private readonly fb = inject(FormBuilder);

  readonly order = signal<OrderDetail | null>(null);
  readonly loading = signal(true);
  readonly saving = signal(false);
  readonly statuses = ORDER_STATUSES;

  readonly statusForm = this.fb.group({
    orderStatus: ['' as OrderStatus, Validators.required],
    trackingNumber: [''],
    courierName: [''],
    remarks: [''],
  });

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.load(id);
  }

  private load(id: number): void {
    this.loading.set(true);
    this.orderService.getById(id).subscribe({
      next: (order) => {
        this.order.set(order);
        this.statusForm.patchValue({
          orderStatus: order.orderStatus,
          trackingNumber: order.trackingNumber,
          courierName: order.courierName,
        });
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  updateStatus(): void {
    const order = this.order();
    if (!order || this.statusForm.invalid) return;

    this.saving.set(true);
    const value = this.statusForm.getRawValue();
    this.orderService.updateStatus(order.id, {
      orderStatus: value.orderStatus!,
      trackingNumber: value.trackingNumber || undefined,
      courierName: value.courierName || undefined,
      remarks: value.remarks || undefined,
    }).subscribe({
      next: (updated) => {
        this.order.set(updated);
        this.toast.success('Order status updated successfully');
        this.saving.set(false);
      },
      error: () => this.saving.set(false),
    });
  }
}
