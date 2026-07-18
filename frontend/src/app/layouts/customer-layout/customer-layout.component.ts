import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { FooterComponent } from '../../shared/components/footer/footer.component';
import { HeaderComponent } from '../../shared/components/header/header.component';

@Component({
  selector: 'app-customer-layout',
  standalone: true,
  imports: [RouterOutlet, HeaderComponent, FooterComponent],
  template: `
    <app-header />
    <main class="page-content">
      <router-outlet />
    </main>
    <app-footer />
  `,
  styles: [`
    .page-content {
      min-height: calc(100vh - var(--header-height) - 320px);
    }
  `],
})
export class CustomerLayoutComponent {
}
