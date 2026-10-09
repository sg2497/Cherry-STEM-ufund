import { TestBed } from '@angular/core/testing';
import { Cupboard } from './cupboard';

describe('Cupboard', () => {
  let service: Cupboard;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(Cupboard);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
