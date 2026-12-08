import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';

import { MemberView } from '../core/api.models';
import { photoUrl } from '../core/api.service';

/**
 * Shows a family member as a colored circle with photo or symbol. Color is never the only hint: the name is always
 * there as well, visible or for screen readers (NFA-54).
 */
@Component({
  selector: 'app-member-avatar',
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <span
      class="avatar"
      [class.large]="size() === 'large'"
      [style.border-color]="member().colorHex"
      [attr.aria-label]="showName() ? null : member().displayName"
      [attr.role]="showName() ? null : 'img'"
    >
      @if (member().hasPhoto) {
        <img [src]="photo()" alt="" />
      } @else {
        <span class="emoji" aria-hidden="true">{{ member().symbolEmoji }}</span>
      }
    </span>
    @if (showName()) {
      <span class="name">{{ member().displayName }}</span>
    }
  `,
  styles: `
    :host {
      display: inline-flex;
      flex-direction: column;
      align-items: center;
      gap: 0.4rem;
    }
    .avatar {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      width: 3rem;
      height: 3rem;
      border: 0.3rem solid;
      border-radius: 50%;
      overflow: hidden;
      background: #fff;
      flex-shrink: 0;
    }
    .avatar.large {
      width: 7rem;
      height: 7rem;
      border-width: 0.5rem;
    }
    .emoji {
      font-size: 1.6rem;
      line-height: 1;
    }
    .large .emoji {
      font-size: 4rem;
    }
    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
    .name {
      font-weight: 600;
      text-align: center;
      overflow-wrap: anywhere;
    }
  `,
})
export class MemberAvatarComponent {
  readonly member = input.required<MemberView>();
  readonly size = input<'small' | 'large'>('small');
  readonly showName = input(false);
  /** Changes after a new photo was uploaded, so that the browser does not show the old one. */
  readonly photoVersion = input<number | string>('');

  protected readonly photo = computed(() => photoUrl(this.member().id, this.photoVersion()));
}
