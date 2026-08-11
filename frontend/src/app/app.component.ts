import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  template: `
    <header class="app-header">
      <div class="container">
        <h1>👥 Employee Management</h1>
        <nav>
          <a routerLink="/employees" routerLinkActive="active">Employees</a>
          <a routerLink="/departments" routerLinkActive="active">Departments</a>
        </nav>
      </div>
    </header>

    <main class="container">
      <router-outlet />
    </main>
  `,
  styles: [`
    .app-header {
      background: #2c3e50;
      color: white;
      padding: 1rem 0;
      margin-bottom: 2rem;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    }
    .app-header .container {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
    .app-header h1 { color: white; margin: 0; font-size: 1.3rem; }
    .app-header nav a {
      color: white;
      text-decoration: none;
      margin-left: 1.5rem;
      padding: 0.4rem 0.8rem;
      border-radius: 4px;
      font-size: 0.95rem;
      transition: background 0.15s;
    }
    .app-header nav a:hover { background: rgba(255, 255, 255, 0.1); }
    .app-header nav a.active { background: #3498db; }

    .container {
      max-width: 1100px;
      margin: 0 auto;
      padding: 0 1.5rem;
    }
  `]
})
export class AppComponent {}
