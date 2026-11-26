import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ListaSanduche } from './lista-sanduche';

describe('ListaSanduche', () => {
  let component: ListaSanduche;
  let fixture: ComponentFixture<ListaSanduche>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ListaSanduche],
    }).compileComponents();

    fixture = TestBed.createComponent(ListaSanduche);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
