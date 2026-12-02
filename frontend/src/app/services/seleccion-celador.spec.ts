import { TestBed } from '@angular/core/testing';
import { SeleccionCelador } from './seleccion-celador';

describe('SeleccionCelador', () => {
  let service: SeleccionCelador;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(SeleccionCelador);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
