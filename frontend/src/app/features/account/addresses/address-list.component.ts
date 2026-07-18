import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { AddressService } from '../../../core/services/address.service';
import { ConfirmDialogService } from '../../../core/services/confirm-dialog.service';
import { ToastService } from '../../../core/services/toast.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { Address, AddressRequest } from '../../../shared/models';

@Component({
  selector: 'app-address-list',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatButtonModule, MatIconModule, MatFormFieldModule, MatInputModule, EmptyStateComponent],
  templateUrl: './address-list.component.html',
  styleUrl: './address-list.component.scss',
})
export class AddressListComponent implements OnInit {
  private readonly addressService = inject(AddressService);
  private readonly confirmDialog = inject(ConfirmDialogService);
  private readonly toast = inject(ToastService);
  private readonly fb = inject(FormBuilder);

  readonly addresses = signal<Address[]>([]);
  readonly loading = signal(true);
  readonly showForm = signal(false);
  readonly editingId = signal<number | null>(null);
  readonly saving = signal(false);

  readonly form = this.fb.group({
    fullName: ['', Validators.required],
    phone: ['', [Validators.required, Validators.pattern(/^[6-9]\d{9}$/)]],
    addressLine1: ['', Validators.required],
    addressLine2: [''],
    landmark: [''],
    city: ['', Validators.required],
    state: ['', Validators.required],
    postalCode: ['', [Validators.required, Validators.pattern(/^\d{6}$/)]],
    isDefault: [false],
  });

  ngOnInit(): void {
    this.load();
  }

  private load(): void {
    this.loading.set(true);
    this.addressService.list().subscribe({
      next: (addresses) => {
        this.addresses.set(addresses);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  openAddForm(): void {
    this.editingId.set(null);
    this.form.reset({ isDefault: false });
    this.showForm.set(true);
  }

  openEditForm(address: Address): void {
    this.editingId.set(address.id);
    this.form.patchValue(address);
    this.showForm.set(true);
  }

  cancelForm(): void {
    this.showForm.set(false);
    this.editingId.set(null);
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    const value = this.form.getRawValue();
    const request: AddressRequest = {
      fullName: value.fullName!,
      phone: value.phone!,
      addressLine1: value.addressLine1!,
      addressLine2: value.addressLine2 || undefined,
      landmark: value.landmark || undefined,
      city: value.city!,
      state: value.state!,
      postalCode: value.postalCode!,
      country: 'India',
      addressType: 'BOTH',
      isDefault: !!value.isDefault,
    };

    const editingId = this.editingId();
    const request$ = editingId ? this.addressService.update(editingId, request) : this.addressService.create(request);

    request$.subscribe({
      next: () => {
        this.toast.success(editingId ? 'Address updated successfully' : 'Address added successfully');
        this.saving.set(false);
        this.showForm.set(false);
        this.load();
      },
      error: () => this.saving.set(false),
    });
  }

  delete(address: Address): void {
    this.confirmDialog.confirm({
      title: 'Delete Address',
      message: `Are you sure you want to delete the address for ${address.fullName}?`,
      danger: true,
    }).subscribe((confirmed) => {
      if (!confirmed) return;
      this.addressService.delete(address.id).subscribe(() => {
        this.toast.info('Address deleted');
        this.load();
      });
    });
  }

  setDefault(address: Address): void {
    this.addressService.setDefault(address.id).subscribe(() => {
      this.toast.success('Default address updated');
      this.load();
    });
  }
}
