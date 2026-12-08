import { ChangeDetectionStrategy, Component, forwardRef, input, signal } from '@angular/core';
import { ControlValueAccessor, NG_VALUE_ACCESSOR } from '@angular/forms';

/** One choice of a picker: a color (hex) or a symbol (emoji). */
export interface Choice {
  key: string;
  label: string;
  hex?: string;
  emoji?: string;
}

/**
 * Picks one color or one symbol from a fixed list, usable in reactive forms. Taken choices are shown but cannot be
 * selected (e.g. a color that another member already has).
 */
@Component({
  selector: 'app-choice-picker',
  changeDetection: ChangeDetectionStrategy.OnPush,
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => ChoicePickerComponent),
      multi: true,
    },
  ],
  template: `
    <div class="choices" role="radiogroup" [attr.aria-label]="label()">
      @for (choice of choices(); track choice.key) {
        <button
          type="button"
          role="radio"
          class="choice"
          [class.selected]="value() === choice.key"
          [attr.aria-checked]="value() === choice.key"
          [disabled]="disabled() || taken().includes(choice.key)"
          [title]="taken().includes(choice.key) ? choice.label + ' (schon vergeben)' : choice.label"
          [attr.aria-label]="
            taken().includes(choice.key) ? choice.label + ', schon vergeben' : choice.label
          "
          (click)="select(choice.key)"
        >
          @if (choice.hex) {
            <span class="swatch" [style.background]="choice.hex"></span>
          }
          @if (choice.emoji) {
            <span class="emoji" aria-hidden="true">{{ choice.emoji }}</span>
          }
        </button>
      }
    </div>
  `,
  styles: `
    .choices {
      display: flex;
      flex-wrap: wrap;
      gap: 0.5rem;
    }
    .choice {
      width: 3.25rem;
      height: 3.25rem;
      padding: 0;
      display: inline-flex;
      align-items: center;
      justify-content: center;
      border: 2px solid var(--border);
      border-radius: 0.75rem;
      background: #fff;
      cursor: pointer;
    }
    .choice.selected {
      border: 4px solid var(--text);
      box-shadow: 0 0 0 2px #fff inset;
    }
    .choice:disabled {
      opacity: 0.25;
      cursor: not-allowed;
    }
    .swatch {
      width: 2rem;
      height: 2rem;
      border-radius: 50%;
    }
    .emoji {
      font-size: 1.8rem;
      line-height: 1;
    }
  `,
})
export class ChoicePickerComponent implements ControlValueAccessor {
  readonly choices = input.required<Choice[]>();
  readonly taken = input<string[]>([]);
  readonly label = input.required<string>();

  protected readonly value = signal<string | null>(null);
  protected readonly disabled = signal(false);

  private onChange: (value: string | null) => void = () => undefined;
  private onTouched: () => void = () => undefined;

  protected select(key: string): void {
    this.value.set(key);
    this.onChange(key);
    this.onTouched();
  }

  writeValue(value: string | null): void {
    this.value.set(value);
  }

  registerOnChange(fn: (value: string | null) => void): void {
    this.onChange = fn;
  }

  registerOnTouched(fn: () => void): void {
    this.onTouched = fn;
  }

  setDisabledState(isDisabled: boolean): void {
    this.disabled.set(isDisabled);
  }
}
