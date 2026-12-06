import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';

import { CreateHikeComponent } from './create-hike.component';

describe('CreateHikeComponent', () => {
  let component: CreateHikeComponent;
  let fixture: ComponentFixture<CreateHikeComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CreateHikeComponent],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([])
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(CreateHikeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});