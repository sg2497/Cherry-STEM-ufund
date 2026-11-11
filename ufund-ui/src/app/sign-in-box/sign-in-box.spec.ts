import { ComponentFixture, TestBed } from '@angular/core/testing';
import { SignInBox } from './sign-in-box';
import { provideRouter } from '@angular/router';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';

describe('SignInBox', () => {
  let component: SignInBox;
  let fixture: ComponentFixture<SignInBox>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SignInBox],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])]
    }).compileComponents();

    fixture = TestBed.createComponent(SignInBox);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
