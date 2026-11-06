import { ComponentFixture, TestBed } from '@angular/core/testing';
import { SignUpBox } from './sign-up-box';

describe('SignUpBox', () => {
  let component: SignUpBox;
  let fixture: ComponentFixture<SignUpBox>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SignUpBox],
    }).compileComponents();

    fixture = TestBed.createComponent(SignUpBox);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
