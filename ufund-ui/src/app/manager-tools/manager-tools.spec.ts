import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ManagerTools } from './manager-tools';

describe('ManagerTools', () => {
  let component: ManagerTools;
  let fixture: ComponentFixture<ManagerTools>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ManagerTools],
    }).compileComponents();

    fixture = TestBed.createComponent(ManagerTools);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
