import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HelperTools } from './helper-tools';

describe('HelperTools', () => {
  let component: HelperTools;
  let fixture: ComponentFixture<HelperTools>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HelperTools],
    }).compileComponents();

    fixture = TestBed.createComponent(HelperTools);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
