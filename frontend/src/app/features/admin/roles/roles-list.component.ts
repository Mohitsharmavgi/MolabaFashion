import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { RoleAdminService } from '../../../core/services/admin/role-admin.service';
import { ConfirmDialogService } from '../../../core/services/confirm-dialog.service';
import { ToastService } from '../../../core/services/toast.service';
import { PermissionEntry, RoleEntry, RoleUpdateRequest } from '../../../shared/models';
import { RoleFormDialogComponent } from './role-form-dialog.component';

const BUILT_IN_ROLES = ['ADMIN', 'CUSTOMER', 'EMPLOYEE'];

@Component({
  selector: 'app-roles-list',
  standalone: true,
  imports: [CommonModule, MatButtonModule, MatIconModule, MatTableModule],
  templateUrl: './roles-list.component.html',
  styleUrl: './roles-list.component.scss',
})
export class RolesListComponent implements OnInit {
  private readonly roleService = inject(RoleAdminService);
  private readonly dialog = inject(MatDialog);
  private readonly confirmDialog = inject(ConfirmDialogService);
  private readonly toast = inject(ToastService);

  readonly roles = signal<RoleEntry[]>([]);
  readonly permissions = signal<PermissionEntry[]>([]);
  readonly loading = signal(true);
  readonly displayedColumns = ['name', 'description', 'permissionCount', 'actions'];

  ngOnInit(): void {
    this.roleService.listPermissions().subscribe((permissions) => this.permissions.set(permissions));
    this.load();
  }

  private load(): void {
    this.loading.set(true);
    this.roleService.listRoles().subscribe({
      next: (roles) => {
        this.roles.set(roles);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  isBuiltIn(role: RoleEntry): boolean {
    return BUILT_IN_ROLES.includes(role.name);
  }

  openCreate(): void {
    this.dialog.open(RoleFormDialogComponent, {
      width: '600px',
      data: { role: null, permissions: this.permissions() },
    }).afterClosed().subscribe((result: RoleUpdateRequest) => {
      if (!result) return;
      this.roleService.create(result).subscribe(() => {
        this.toast.success('Role created successfully');
        this.load();
      });
    });
  }

  openEdit(role: RoleEntry): void {
    this.dialog.open(RoleFormDialogComponent, {
      width: '600px',
      data: { role, permissions: this.permissions() },
    }).afterClosed().subscribe((result: RoleUpdateRequest) => {
      if (!result) return;
      this.roleService.update(role.id, result).subscribe(() => {
        this.toast.success('Role updated successfully');
        this.load();
      });
    });
  }

  delete(role: RoleEntry): void {
    this.confirmDialog.confirm({
      title: 'Delete Role',
      message: `Delete role "${role.name}"?`,
      danger: true,
    }).subscribe((confirmed) => {
      if (!confirmed) return;
      this.roleService.delete(role.id).subscribe(() => {
        this.toast.info('Role deleted');
        this.load();
      });
    });
  }
}
