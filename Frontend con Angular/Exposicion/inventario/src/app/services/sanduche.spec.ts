import { TestBed } from '@angular/core/testing';
import { Sanduche } from './sanduche';

describe('Sanduche', () => {
  let service: Sanduche;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(Sanduche);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
