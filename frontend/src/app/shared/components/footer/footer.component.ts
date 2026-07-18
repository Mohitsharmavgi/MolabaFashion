import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { RouterLink } from '@angular/router';
import { ToastService } from '../../../core/services/toast.service';

@Component({
  selector: 'app-footer',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, MatIconModule, MatButtonModule],
  templateUrl: './footer.component.html',
  styleUrl: './footer.component.scss',
})
export class FooterComponent {
  newsletterEmail = '';
  readonly currentYear = new Date().getFullYear();

  constructor(private readonly toast: ToastService) {}

  subscribe(form: NgForm): void {
    if (form.invalid) {
      return;
    }
    this.toast.success('Thanks for subscribing! Watch your inbox for festive offers.');
    this.newsletterEmail = '';
    form.resetForm();
  }
}
