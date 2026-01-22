import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PopupTicket } from './popup-ticket';

describe('PopupTicket', () => {
  let component: PopupTicket;
  let fixture: ComponentFixture<PopupTicket>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PopupTicket]
    })
    .compileComponents();

    fixture = TestBed.createComponent(PopupTicket);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
