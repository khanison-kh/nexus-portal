import { Component, Inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'popup-ticket',
  standalone: true,
  imports: [CommonModule, MatDialogModule, MatIconModule],
  templateUrl: 'popup-ticket.html'
})
export class PopupTicket {
  constructor(
    public dialogRef: MatDialogRef<PopupTicket>,
    @Inject(MAT_DIALOG_DATA) public data: any
  ) {}

  close() {
    this.dialogRef.close();
  }
}
