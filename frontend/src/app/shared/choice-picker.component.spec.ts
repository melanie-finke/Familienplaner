import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { FormControl, ReactiveFormsModule } from '@angular/forms';

import { Choice, ChoicePickerComponent } from './choice-picker.component';

@Component({
  imports: [ReactiveFormsModule, ChoicePickerComponent],
  template: `<app-choice-picker
    [formControl]="control"
    label="Farbe"
    [choices]="choices"
    [taken]="['BLUE']"
  />`,
})
class HostComponent {
  control = new FormControl<string | null>('RED');
  choices: Choice[] = [
    { key: 'RED', label: 'Rot', hex: '#C62828' },
    { key: 'BLUE', label: 'Blau', hex: '#1565C0' },
    { key: 'GREEN', label: 'Grün', hex: '#2E7D32' },
  ];
}

describe('ChoicePickerComponent', () => {
  it('marks the current value, disables taken choices and reports a new choice', async () => {
    const fixture = TestBed.createComponent(HostComponent);
    await fixture.whenStable();
    const buttons = Array.from(
      fixture.nativeElement.querySelectorAll('button'),
    ) as HTMLButtonElement[];

    expect(buttons[0].getAttribute('aria-checked')).toBe('true');
    expect(buttons[1].disabled).toBe(true);
    expect(buttons[1].getAttribute('aria-label')).toBe('Blau, schon vergeben');

    buttons[2].click();
    await fixture.whenStable();
    expect(fixture.componentInstance.control.value).toBe('GREEN');
    expect(buttons[2].getAttribute('aria-checked')).toBe('true');
  });
});
