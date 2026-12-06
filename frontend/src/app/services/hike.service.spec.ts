import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';

import { HikeService } from './hike.service';

describe('HikeService', () => {
  let service: HikeService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });

    service = TestBed.inject(HikeService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});