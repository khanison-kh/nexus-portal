import { TestBed } from '@angular/core/testing';

import { GestionTicket } from './gestion-ticket';

describe('GestionTicket', () => {
  let service: GestionTicket;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(GestionTicket);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
