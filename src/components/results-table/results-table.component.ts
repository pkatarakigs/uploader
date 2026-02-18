
import { Component, ChangeDetectionStrategy, input, computed, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TransformedData } from '../../types';

@Component({
  selector: 'app-results-table',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './results-table.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ResultsTableComponent {
  data = input<TransformedData[] | null>(null);
  
  headers = computed(() => {
    const d = this.data();
    if (!d || d.length === 0) {
      return [];
    }
    return Object.keys(d[0]);
  });

  downloadCSV() {
    const tableData = this.data();
    if (!tableData || tableData.length === 0) {
      return;
    }

    const headers = this.headers();
    const csvRows = [
      headers.join(','),
      ...tableData.map(row => 
        headers.map(header => {
          const value = row[header];
          // Quote values that contain commas
          return (value?.toString() ?? '').includes(',') ? `"${value}"` : value;
        }).join(',')
      )
    ];

    const csvString = csvRows.join('\n');
    const blob = new Blob([csvString], { type: 'text/csv' });
    const url = window.URL.createObjectURL(blob);

    const a = document.createElement('a');
    a.setAttribute('hidden', '');
    a.setAttribute('href', url);
    a.setAttribute('download', 'transformed-data.csv');
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    window.URL.revokeObjectURL(url);
  }
}
