import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { PermissionEntry, RoleEntry } from '../../../shared/models';

export interface RoleDialogData {
  role: RoleEntry | null;
  permissions: PermissionEntry[];
}

interface PermissionGroup {
  module: string;
  permissions: PermissionEntry[];
}

@Component({
  selector: 'app-role-form-dialog',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatDialogModule, MatButtonModule, MatFormFieldModule, MatInputModule, MatCheckboxModule],
  templateUrl: './role-form-dialog.component.html',
  styleUrl: './role-form-dialog.component.scss',
})
export class RoleFormDialogComponent {
  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<RoleFormDialogComponent>);
  readonly data = inject<RoleDialogData>(MAT_DIALOG_DATA);

  readonly selectedPermissionIds = new Set<number>(this.data.role?.permissions.map((p) => p.id) ?? []);

  readonly permissionGroups: PermissionGroup[] = Object.values(
    this.data.permissions.reduce((groups, permission) => {
      groups[permission.module] = groups[permission.module] || { module: permission.module, permissions: [] };
      groups[permission.module].permissions.push(permission);
      return groups;
    }, {} as Record<string, PermissionGroup>),
  );

  readonly form = this.fb.group({
    name: [this.data.role?.name ?? '', Validators.required],
    description: [this.data.role?.description ?? ''],
  });

  isChecked(permissionId: number): boolean {
    return this.selectedPermissionIds.has(permissionId);
  }

  togglePermission(permissionId: number): void {
    if (this.selectedPermissionIds.has(permissionId)) {
      this.selectedPermissionIds.delete(permissionId);
    } else {
      this.selectedPermissionIds.add(permissionId);
    }
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const value = this.form.getRawValue();
    this.dialogRef.close({
      name: value.name!,
      description: value.description || undefined,
      permissionIds: [...this.selectedPermissionIds],
    });
  }

  cancel(): void {
    this.dialogRef.close();
  }
}
