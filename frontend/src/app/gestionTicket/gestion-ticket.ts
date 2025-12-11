import { Component, inject, input, OnInit, output } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { Header } from '../header/header';

@Component({
  selector: 'gestion-ticket',
  standalone: true,
  templateUrl: './gestion-ticket.html',
  styleUrls: ['./gestion-ticket.css'],
  imports: [CommonModule, Header]
})
export class GestionTicket
{

}
