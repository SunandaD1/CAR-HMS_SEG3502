import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';

import { TrailService } from './trail.service';

describe('TrailService', () => {
  let service: TrailService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });

    service = TestBed.inject(TrailService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});