import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';

import { HikeListComponent } from './hike-list.component';

describe('HikeListComponent', () => {
  let component: HikeListComponent;
  let fixture: ComponentFixture<HikeListComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HikeListComponent],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(HikeListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});