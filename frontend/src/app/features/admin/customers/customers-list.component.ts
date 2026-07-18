import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { MatTableModule } from '@angular/material/table';
import { UserAdminService } from '../../../core/services/admin/user-admin.service';
import { ToastService } from '../../../core/services/toast.service';
import { AdminUserSummary } from '../../../shared/models';

@Component({
  selector: 'app-customers-list',
  standalone: true,
  imports: [CommonModule, FormsModule, MatButtonModule, MatTableModule, MatPaginatorModule, MatFormFieldModule, MatInputModule, MatSlideToggleModule],
  templateUrl: './customers-list.component.html',
  styleUrl: './customers-list.component.scss',
})
export class CustomersListComponent implements OnInit {
  private readonly userService = inject(UserAdminService);
  private readonly toast = inject(ToastService);

  readonly customers = signal<AdminUserSummary[]>([]);
  readonly totalElements = signal(0);
  readonly pageIndex = signal(0);
  readonly pageSize = signal(20);
  readonly loading = signal(true);
  readonly displayedColumns = ['name', 'email', 'phone', 'verified', 'joined', 'active'];
  keyword = '';

  ngOnInit(): void {
    this.load();
  }

  private load(): void {
    this.loading.set(true);
    this.userService.search('CUSTOMER', this.keyword || undefined, this.pageIndex(), this.pageSize()).subscribe({
      next: (page) => {
        this.customers.set(page.content);
        this.totalElements.set(page.totalElements);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  search(): void {
    this.pageIndex.set(0);
    this.load();
  }

  onPageChange(event: PageEvent): void {
    this.pageIndex.set(event.pageIndex);
    this.pageSize.set(event.pageSize);
    this.load();
  }

  toggleActive(customer: AdminUserSummary): void {
    this.userService.update(customer.id, { active: !customer.active }).subscribe(() => {
      this.toast.success(customer.active ? 'Customer account suspended' : 'Customer account reactivated');
      this.load();
    });
  }
}
