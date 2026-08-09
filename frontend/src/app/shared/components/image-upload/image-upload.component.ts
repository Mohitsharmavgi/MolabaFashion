import { CommonModule } from '@angular/common';
import { Component, Input, forwardRef, signal } from '@angular/core';
import { FormsModule, NG_VALUE_ACCESSOR, ControlValueAccessor } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { ImageUploadService } from '../../../core/services/image-upload.service';
import { ToastService } from '../../../core/services/toast.service';

@Component({
  selector: 'app-image-upload',
  standalone: true,
  imports: [CommonModule, FormsModule, MatButtonModule, MatIconModule, MatProgressSpinnerModule],
  templateUrl: './image-upload.component.html',
  styleUrl: './image-upload.component.scss',
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => ImageUploadComponent),
      multi: true,
    },
  ],
})
export class ImageUploadComponent implements ControlValueAccessor {
  @Input({ required: true }) subfolder!: string;

  readonly value = signal('');
  readonly previewUrl = signal<string | null>(null);
  readonly uploading = signal(false);
  readonly disabled = signal(false);

  private onChange: (value: string) => void = () => {};
  private onTouched: () => void = () => {};
  private objectUrl: string | null = null;

  constructor(
    private readonly uploadService: ImageUploadService,
    private readonly toast: ToastService,
  ) {}

  writeValue(value: string | null): void {
    this.value.set(value ?? '');
  }

  registerOnChange(fn: (value: string) => void): void {
    this.onChange = fn;
  }

  registerOnTouched(fn: () => void): void {
    this.onTouched = fn;
  }

  setDisabledState(isDisabled: boolean): void {
    this.disabled.set(isDisabled);
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    input.value = '';
    if (!file) return;

    this.revokeObjectUrl();
    this.objectUrl = URL.createObjectURL(file);
    this.previewUrl.set(this.objectUrl);
    this.uploading.set(true);

    this.uploadService.upload(file, this.subfolder).subscribe({
      next: (response) => {
        this.uploading.set(false);
        this.previewUrl.set(null);
        this.revokeObjectUrl();
        this.setValue(response.url);
        this.toast.success('Image uploaded');
      },
      error: () => {
        this.uploading.set(false);
        this.previewUrl.set(null);
        this.revokeObjectUrl();
      },
    });
  }

  onUrlInput(url: string): void {
    this.setValue(url);
  }

  clear(): void {
    this.revokeObjectUrl();
    this.previewUrl.set(null);
    this.setValue('');
  }

  displayUrl(): string | null {
    return this.previewUrl() ?? (this.value() || null);
  }

  private setValue(url: string): void {
    this.value.set(url);
    this.onChange(url);
    this.onTouched();
  }

  private revokeObjectUrl(): void {
    if (this.objectUrl) {
      URL.revokeObjectURL(this.objectUrl);
      this.objectUrl = null;
    }
  }
}
