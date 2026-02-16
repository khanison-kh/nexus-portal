import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TicketPopup } from '../ticket-popup/ticket-popup';

describe('TicketPopup', () => {
  let component: TicketPopup;
  let fixture: ComponentFixture<TicketPopup>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TicketPopup]
    })
    .compileComponents();

    fixture = TestBed.createComponent(TicketPopup);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
