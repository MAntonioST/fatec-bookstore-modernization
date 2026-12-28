import { Component } from '@angular/core';

@Component({
  selector: 'app-root',
  standalone: true,
  template: `
    <main class="shell">
      <p class="eyebrow">Projeto educacional · modernização em andamento</p>
      <h1>FatecBookStore</h1>
      <p>A nova experiência da livraria começa aqui.</p>
      <p class="note">Esta tela é apenas o scaffold inicial. O catálogo será o primeiro fluxo funcional.</p>
    </main>
  `,
  styles: [`
    :host { display: block; min-height: 100vh; color: #172033; font-family: Inter, system-ui, sans-serif; }
    .shell { box-sizing: border-box; max-width: 820px; margin: 0 auto; padding: 12vh 24px; }
    .eyebrow { color: #53627a; font-size: .82rem; letter-spacing: .08em; text-transform: uppercase; }
    h1 { margin: 12px 0; font-size: clamp(2.5rem, 8vw, 5rem); line-height: 1; }
    .note { margin-top: 32px; padding: 16px; border-left: 3px solid #3659d9; background: #f3f5fb; }
  `]
})
export class AppComponent {}
