import { ComponentFixture, TestBed } from '@angular/core/testing';
import { SignUpBox } from './sign-up-box';
import { provideRouter } from '@angular/router';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
describe('SignUpBox', () => {
  let component: SignUpBox;
  let fixture: ComponentFixture<SignUpBox>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SignUpBox],
       providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(SignUpBox);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
