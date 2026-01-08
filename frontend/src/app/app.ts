import { Component, signal } from '@angular/core';
import { GestionTicket } from './gestionTicket/gestion-ticket';
import { SideBar } from './side-bar/side-bar';

@Component({
  selector: 'app-root',
  imports: [GestionTicket, SideBar],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App
{

}
