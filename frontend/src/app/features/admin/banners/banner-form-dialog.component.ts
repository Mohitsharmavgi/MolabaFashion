import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { ImageUploadComponent } from '../../../shared/components/image-upload/image-upload.component';
import { Banner } from '../../../shared/models';

@Component({
  selector: 'app-banner-form-dialog',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatDialogModule, MatButtonModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatSlideToggleModule, ImageUploadComponent],
  templateUrl: './banner-form-dialog.component.html',
})
export class BannerFormDialogComponent {
  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<BannerFormDialogComponent>);
  readonly data = inject<Banner | null>(MAT_DIALOG_DATA);

  readonly form = this.fb.group({
    title: [this.data?.title ?? '', Validators.required],
    subtitle: [this.data?.subtitle ?? ''],
    imageUrl: [this.data?.imageUrl ?? '', Validators.required],
    linkUrl: [this.data?.linkUrl ?? ''],
    position: [this.data?.position ?? 'HERO_SLIDER', Validators.required],
    displayOrder: [this.data?.displayOrder ?? 0],
    active: [this.data?.active ?? true],
  });

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.dialogRef.close(this.form.getRawValue());
  }

  cancel(): void {
    this.dialogRef.close();
  }
}
