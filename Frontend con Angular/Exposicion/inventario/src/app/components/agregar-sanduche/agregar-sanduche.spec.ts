import { ComponentFixture, TestBed } from '@angular/core/testing';
import { AgregarSanduche } from './agregar-sanduche';

describe('AgregarSanduche', () => {
  let component: AgregarSanduche;
  let fixture: ComponentFixture<AgregarSanduche>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AgregarSanduche],
    }).compileComponents();

    fixture = TestBed.createComponent(AgregarSanduche);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
