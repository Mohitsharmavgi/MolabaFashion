import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSelectModule } from '@angular/material/select';
import { MatTableModule } from '@angular/material/table';
import { RouterLink } from '@angular/router';
import { OrderAdminService } from '../../../core/services/admin/order-admin.service';
import { ToastService } from '../../../core/services/toast.service';
import { AdminReturnRequest } from '../../../shared/models';

const RETURN_STATUSES = ['REQUESTED', 'APPROVED', 'REJECTED', 'PICKED_UP', 'REFUNDED', 'COMPLETED'];

@Component({
  selector: 'app-returns-list',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, MatButtonModule, MatTableModule, MatPaginatorModule, MatSelectModule, MatFormFieldModule, MatInputModule],
  templateUrl: './returns-list.component.html',
  styleUrl: './returns-list.component.scss',
})
export class ReturnsListComponent implements OnInit {
  private readonly orderService = inject(OrderAdminService);
  private readonly toast = inject(ToastService);

  readonly requests = signal<AdminReturnRequest[]>([]);
  readonly totalElements = signal(0);
  readonly pageIndex = signal(0);
  readonly pageSize = signal(20);
  readonly loading = signal(true);
  readonly statuses = RETURN_STATUSES;
  readonly displayedColumns = ['order', 'product', 'type', 'reason', 'status', 'actions'];
  readonly refundAmounts: Record<number, number | null> = {};
  readonly selectedStatuses: Record<number, string> = {};

  ngOnInit(): void {
    this.load();
  }

  private load(): void {
    this.loading.set(true);
    this.orderService.searchReturnRequests(this.pageIndex(), this.pageSize()).subscribe({
      next: (page) => {
        this.requests.set(page.content);
        this.totalElements.set(page.totalElements);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  onPageChange(event: PageEvent): void {
    this.pageIndex.set(event.pageIndex);
    this.pageSize.set(event.pageSize);
    this.load();
  }

  updateStatus(request: AdminReturnRequest): void {
    const status = this.selectedStatuses[request.id] || request.status;
    this.orderService.updateReturnRequestStatus(request.id, {
      status,
      refundAmount: this.refundAmounts[request.id] ?? undefined,
    }).subscribe(() => {
      this.toast.success('Return/exchange request updated');
      this.load();
    });
  }

  statusClass(status: string): string {
    return status.toLowerCase().replace(/_/g, '-');
  }
}
