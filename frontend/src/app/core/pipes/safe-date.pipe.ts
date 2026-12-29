import { Pipe, PipeTransform } from '@angular/core';

@Pipe({ name: 'safeDate', standalone: true })
export class SafeDatePipe implements PipeTransform {
  transform(value: any): string {
    if (!value) return '';
    let date: Date;
    if (Array.isArray(value)) {
      date = new Date(value[0], value[1] - 1, value[2], value[3] ?? 0, value[4] ?? 0, value[5] ?? 0);
    } else {
      date = new Date(value);
    }
    if (isNaN(date.getTime())) return '';
    return date.toLocaleDateString('en-GB', {
      year: 'numeric', month: 'short', day: '2-digit'
    });
  }
}
