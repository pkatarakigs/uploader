import { Component, ChangeDetectionStrategy, signal, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ApiService } from './services/api.service';
import { FileUploaderComponent } from './components/file-uploader/file-uploader.component';
import { ResultsTableComponent } from './components/results-table/results-table.component';
import { TransformedData } from './types';

type ServerStatus = 'connecting' | 'online' | 'offline';
type DbStatus = 'unknown' | 'connected' | 'disconnected';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FileUploaderComponent, ResultsTableComponent],
  templateUrl: './app.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AppComponent implements OnInit {
  private apiService = inject(ApiService);

  isProcessing = signal(false);
  transformedData = signal<TransformedData[] | null>(null);
  errorMessage = signal<string | null>(null);
  
  serverStatus = signal<ServerStatus>('connecting');
  dbStatus = signal<DbStatus>('unknown');

  ngOnInit(): void {
    this.apiService.checkBackendStatus().subscribe({
      next: (health) => {
        this.serverStatus.set('online');
        this.dbStatus.set(health.database);
      },
      error: () => {
        this.serverStatus.set('offline');
        this.dbStatus.set('unknown');
      }
    });
  }

  onFileSelected(file: File) {
    this.isProcessing.set(true);
    this.errorMessage.set(null);
    this.transformedData.set(null);

    this.apiService.transformExcel(file).subscribe({
      next: (data) => {
        this.transformedData.set(data);
        this.isProcessing.set(false);
      },
      error: (error) => {
        this.errorMessage.set(error.message);
        this.isProcessing.set(false);
      }
    });
  }

  clearError(): void {
    this.errorMessage.set(null);
  }
}
