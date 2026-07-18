import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSelectModule } from '@angular/material/select';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { MatTableModule } from '@angular/material/table';
import { RoleAdminService } from '../../../core/services/admin/role-admin.service';
import { UserAdminService } from '../../../core/services/admin/user-admin.service';
import { ToastService } from '../../../core/services/toast.service';
import { AdminUserSummary, RoleEntry } from '../../../shared/models';

@Component({
  selector: 'app-user-management',
  standalone: true,
  imports: [CommonModule, FormsModule, MatButtonModule, MatTableModule, MatPaginatorModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatSlideToggleModule],
  templateUrl: './user-management.component.html',
  styleUrl: './user-management.component.scss',
})
export class UserManagementComponent implements OnInit {
  private readonly userService = inject(UserAdminService);
  private readonly roleService = inject(RoleAdminService);
  private readonly toast = inject(ToastService);

  readonly users = signal<AdminUserSummary[]>([]);
  readonly roles = signal<RoleEntry[]>([]);
  readonly totalElements = signal(0);
  readonly pageIndex = signal(0);
  readonly pageSize = signal(20);
  readonly loading = signal(true);
  readonly displayedColumns = ['name', 'email', 'role', 'active', 'joined'];
  keyword = '';

  ngOnInit(): void {
    this.roleService.listRoles().subscribe((roles) => this.roles.set(roles));
    this.load();
  }

  private load(): void {
    this.loading.set(true);
    this.userService.search(undefined, this.keyword || undefined, this.pageIndex(), this.pageSize()).subscribe({
      next: (page) => {
        this.users.set(page.content);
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

  changeRole(user: AdminUserSummary, roleName: string): void {
    this.userService.update(user.id, { roleName }).subscribe(() => {
      this.toast.success(`Role updated to ${roleName}`);
      this.load();
    });
  }

  toggleActive(user: AdminUserSummary): void {
    this.userService.update(user.id, { active: !user.active }).subscribe(() => {
      this.toast.success(user.active ? 'Account suspended' : 'Account reactivated');
      this.load();
    });
  }
}
