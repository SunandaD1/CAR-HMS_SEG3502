import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CreateHikeComponent } from './create-hike.component';

describe('CreateHikeComponent', () => {
  let component: CreateHikeComponent;
  let fixture: ComponentFixture<CreateHikeComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CreateHikeComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(CreateHikeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
