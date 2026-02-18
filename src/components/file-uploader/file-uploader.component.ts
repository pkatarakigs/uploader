
import { Component, ChangeDetectionStrategy, signal, output, model } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-file-uploader',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './file-uploader.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class FileUploaderComponent {
  readonly isProcessing = model.required<boolean>();
  readonly fileSelected = output<File>();

  selectedFile = signal<File | null>(null);
  isDragOver = signal(false);

  onFileSelected(event: Event): void {
    const element = event.target as HTMLInputElement;
    const file = element.files?.[0];
    if (file && this.isValidFileType(file)) {
      this.selectedFile.set(file);
    } else if (file) {
      alert('Invalid file type. Please upload an Excel file (.xlsx, .xls).');
    }
    element.value = '';
  }

  onDrop(event: DragEvent): void {
    event.preventDefault();
    event.stopPropagation();
    this.isDragOver.set(false);
    const file = event.dataTransfer?.files[0];
    if (file && this.isValidFileType(file)) {
      this.selectedFile.set(file);
    } else if (file) {
      alert('Invalid file type. Please upload an Excel file (.xlsx, .xls).');
    }
  }

  onDragOver(event: DragEvent): void {
    event.preventDefault();
    event.stopPropagation();
    this.isDragOver.set(true);
  }

  onDragLeave(event: DragEvent): void {
    event.preventDefault();
    event.stopPropagation();
    this.isDragOver.set(false);
  }

  processFile(): void {
    const file = this.selectedFile();
    if (file && !this.isProcessing()) {
      this.fileSelected.emit(file);
    }
  }

  clearSelection(): void {
    this.selectedFile.set(null);
  }

  private isValidFileType(file: File): boolean {
    const allowedTypes = [
      'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet', // .xlsx
      'application/vnd.ms-excel' // .xls
    ];
    return allowedTypes.includes(file.type);
  }

  formatBytes(bytes: number, decimals = 2): string {
    if (bytes === 0) return '0 Bytes';
    const k = 1024;
    const dm = decimals < 0 ? 0 : decimals;
    const sizes = ['Bytes', 'KB', 'MB', 'GB', 'TB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(dm)) + ' ' + sizes[i];
  }
}
