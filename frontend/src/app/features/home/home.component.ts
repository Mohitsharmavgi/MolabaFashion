import { Component } from '@angular/core';

@Component({
  selector: 'app-home',
  standalone: true,
  template: `
    <div class="container py-7">
      <h1 class="section-title">Welcome to Suvastra</h1>
      <p class="section-subtitle">Premium ethnic fashion — full homepage experience coming together in this build.</p>
    </div>
  `,
})
export class HomeComponent {
}
