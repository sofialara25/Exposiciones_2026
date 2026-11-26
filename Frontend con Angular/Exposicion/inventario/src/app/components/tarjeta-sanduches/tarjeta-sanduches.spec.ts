import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TarjetaSanduches } from './tarjeta-sanduches';

describe('TarjetaSanduches', () => {
  let component: TarjetaSanduches;
  let fixture: ComponentFixture<TarjetaSanduches>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TarjetaSanduches],
    }).compileComponents();

    fixture = TestBed.createComponent(TarjetaSanduches);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
