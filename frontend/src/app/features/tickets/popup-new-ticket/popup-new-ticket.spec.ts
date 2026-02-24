import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PopupNewTicket } from './popup-new-ticket';

describe('PopupNewTicket', () => {
  let component: PopupNewTicket;
  let fixture: ComponentFixture<PopupNewTicket>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PopupNewTicket]
    })
    .compileComponents();

    fixture = TestBed.createComponent(PopupNewTicket);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
