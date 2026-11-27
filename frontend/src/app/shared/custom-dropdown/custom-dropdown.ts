import { Component, input, output, signal, EventEmitter } from '@angular/core';
import {NgIcon} from '@ng-icons/core';

@Component({
  selector: 'app-custom-dropdown',
  imports: [NgIcon],
  templateUrl: './custom-dropdown.html',
  styleUrl: './custom-dropdown.css',
})
export class CustomDropdown<T extends string = string> {
  statuses = input<T[]>([]);

  placeholder = input('Todos');

  selectedStatus = signal<T | ''>('');

  statusSelected = output<T>();

  showStatusDropdown = signal(false);

  toggleStatusDropdown(): void {
    this.showStatusDropdown.update(value => !value);
  }

  selectStatus(status: T): void {
    this.selectedStatus.set(status);
    this.showStatusDropdown.set(false);

    this.statusSelected.emit(status);
  }

  reset(): void {
    this.selectedStatus.set('');
  }
}
