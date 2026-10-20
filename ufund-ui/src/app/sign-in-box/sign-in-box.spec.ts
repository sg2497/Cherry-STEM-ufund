import { ComponentFixture, TestBed } from '@angular/core/testing';
import { SignInBox } from './sign-in-box';

describe('SignInBox', () => {
  let component: SignInBox;
  let fixture: ComponentFixture<SignInBox>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SignInBox],
    }).compileComponents();

    fixture = TestBed.createComponent(SignInBox);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
