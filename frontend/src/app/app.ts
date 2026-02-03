import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { NavigationEnd, Router, RouterModule } from '@angular/router';
import { filter } from 'rxjs/operators';
import { Header } from './header/header';
import { SideBar } from './side-bar/side-bar';

@Component({
  selector: 'app-root',
  imports: [RouterModule, Header, SideBar, CommonModule],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  private router = inject(Router);
  showHeaderAndSidebar = true;

  constructor() {
    this.router.events
      .pipe(filter((event) => event instanceof NavigationEnd))
      .subscribe((event: any) => {
        const url = event.url;
        this.showHeaderAndSidebar = !(
          url === '/' ||
          url.includes('/login') ||
          url.includes('/register')
        );
      });
  }
}
