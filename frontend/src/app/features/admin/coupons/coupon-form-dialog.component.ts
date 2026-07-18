import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { AdminCoupon } from '../../../shared/models';

@Component({
  selector: 'app-coupon-form-dialog',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatDialogModule, MatButtonModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatSlideToggleModule],
  templateUrl: './coupon-form-dialog.component.html',
})
export class CouponFormDialogComponent {
  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<CouponFormDialogComponent>);
  readonly data = inject<AdminCoupon | null>(MAT_DIALOG_DATA);

  readonly form = this.fb.group({
    code: [this.data?.code ?? '', Validators.required],
    description: [this.data?.description ?? ''],
    discountType: [this.data?.discountType ?? 'PERCENTAGE', Validators.required],
    discountValue: [this.data?.discountValue ?? 10, [Validators.required, Validators.min(0.01)]],
    minOrderAmount: [this.data?.minOrderAmount ?? 0],
    maxDiscountAmount: [this.data?.maxDiscountAmount ?? null],
    usageLimit: [this.data?.usageLimit ?? null],
    perUserLimit: [this.data?.perUserLimit ?? 1],
    validFrom: [this.toDateInput(this.data?.validFrom), Validators.required],
    validTo: [this.toDateInput(this.data?.validTo), Validators.required],
    active: [this.data?.active ?? true],
  });

  private toDateInput(value?: string): string {
    if (!value) return '';
    return value.substring(0, 10);
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const value = this.form.getRawValue();
    this.dialogRef.close({
      ...value,
      validFrom: `${value.validFrom}T00:00:00`,
      validTo: `${value.validTo}T23:59:59`,
    });
  }

  cancel(): void {
    this.dialogRef.close();
  }
}
