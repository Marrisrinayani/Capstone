import { Component, Input, OnInit, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ClaimService, ClaimDocumentResponse } from '../../services/claim.service';
import { AlertDialogService } from '../../services/alert-dialog.service';

@Component({
  selector: 'app-claim-documents',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="documents-section">
      <div class="documents-header">
        <h3>Supporting Documents ({{documents().length}})</h3>
        @if (loading()) {
        <div class="loading-spinner">Loading...</div>
        }
      </div>

      @if (documents().length === 0 && !loading()) {
      <div class="no-documents">
        <div class="no-docs-icon">📄</div>
        <p>No documents uploaded for this claim</p>
      </div>
      } @else {
      <div class="documents-grid">
        @for (doc of documents(); track doc.documentId) {
        <div class="document-card">
          <div class="doc-header">
            <div class="doc-icon">{{getDocumentIcon(doc.documentType)}}</div>
            <div class="doc-type">{{formatDocumentType(doc.documentType)}}</div>
          </div>
          
          <div class="doc-info">
            <div class="doc-name" [title]="doc.documentName">{{doc.documentName}}</div>
            <div class="doc-meta">
              <span class="doc-size">{{formatFileSize(doc.fileSize)}}</span>
              <span class="doc-date">{{formatDate(doc.uploadedAt)}}</span>
            </div>
            <div class="doc-uploader">Uploaded by: {{doc.uploadedByName}}</div>
          </div>
          
          <div class="doc-actions">
            <button class="btn-view" (click)="viewDocument(doc)" [disabled]="viewing() === doc.documentId">
              @if (viewing() === doc.documentId) {
              <span class="view-spinner">👁️</span> Viewing...
              } @else {
              👁️ View
              }
            </button>
          </div>
        </div>
        }
      </div>
      }
    </div>

    <!-- Document Viewer Modal -->
    @if (showDocumentViewer() && selectedDocument()) {
    <div class="document-viewer-overlay" (click)="closeDocumentViewer()">
      <div class="document-viewer-modal" (click)="$event.stopPropagation()">
        <div class="viewer-header">
          <div class="viewer-title">
            <span class="doc-icon">{{getDocumentIcon(selectedDocument()!.documentType)}}</span>
            <div class="doc-details">
              <h3>{{selectedDocument()!.documentName}}</h3>
              <p>{{formatDocumentType(selectedDocument()!.documentType)}} • {{formatFileSize(selectedDocument()!.fileSize)}}</p>
            </div>
          </div>
          <button class="btn-close-viewer" (click)="closeDocumentViewer()">×</button>
        </div>
        
        <div class="viewer-content">
          @if (viewing()) {
          <div class="loading-viewer">
            <div class="loading-spinner-large">⏳</div>
            <p>Loading document...</p>
          </div>
          } @else if (isViewable(selectedDocument()!.documentName)) {
            @if (isImage(selectedDocument()!.documentName)) {
            <div class="image-viewer">
              <img [src]="getDocumentViewerUrl(selectedDocument()!)" 
                   [alt]="selectedDocument()!.documentName"
                   class="document-image"
                   (error)="onImageError($event)">
            </div>
            } @else if (isPdf(selectedDocument()!.documentName)) {
            <div class="pdf-viewer">
              <iframe [src]="getDocumentViewerUrl(selectedDocument()!)" 
                      class="document-pdf"
                      frameborder="0">
              </iframe>
            </div>
            }
          } @else {
          <div class="document-info-viewer">
            <div class="info-icon">📄</div>
            <h3>Document Preview Not Available</h3>
            <p>This document type cannot be previewed in the browser.</p>
            <div class="doc-details-list">
              <div class="detail-item">
                <span class="label">File Name:</span>
                <span class="value">{{selectedDocument()!.documentName}}</span>
              </div>
              <div class="detail-item">
                <span class="label">Document Type:</span>
                <span class="value">{{formatDocumentType(selectedDocument()!.documentType)}}</span>
              </div>
              <div class="detail-item">
                <span class="label">File Size:</span>
                <span class="value">{{formatFileSize(selectedDocument()!.fileSize)}}</span>
              </div>
              <div class="detail-item">
                <span class="label">Uploaded By:</span>
                <span class="value">{{selectedDocument()!.uploadedByName}}</span>
              </div>
              <div class="detail-item">
                <span class="label">Upload Date:</span>
                <span class="value">{{formatDate(selectedDocument()!.uploadedAt)}}</span>
              </div>
            </div>
          </div>
          }
        </div>
      </div>
    </div>
    }
  `,
  styles: [`
    .documents-section {
      background: white;
      border-radius: 12px;
      padding: 24px;
      border: 1px solid #e5e7eb;
      margin-top: 24px;
    }

    .documents-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20px;
      padding-bottom: 12px;
      border-bottom: 1px solid #f3f4f6;
    }

    .documents-header h3 {
      margin: 0;
      color: #1f2937;
      font-size: 18px;
      font-weight: 600;
    }

    .loading-spinner {
      color: #6b7280;
      font-size: 14px;
    }

    .no-documents {
      text-align: center;
      padding: 40px;
      color: #6b7280;
    }

    .no-docs-icon {
      font-size: 48px;
      margin-bottom: 16px;
      opacity: 0.5;
    }

    .documents-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
      gap: 16px;
    }

    .document-card {
      border: 1px solid #e5e7eb;
      border-radius: 8px;
      padding: 16px;
      background: #fafafa;
      transition: all 0.2s ease;
    }

    .document-card:hover {
      border-color: #1B5E20;
      box-shadow: 0 4px 12px rgba(27, 94, 32, 0.1);
    }

    .doc-header {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-bottom: 12px;
    }

    .doc-icon {
      font-size: 20px;
    }

    .doc-type {
      background: #1B5E20;
      color: white;
      padding: 2px 8px;
      border-radius: 12px;
      font-size: 11px;
      font-weight: 600;
      text-transform: uppercase;
    }

    .doc-info {
      margin-bottom: 16px;
    }

    .doc-name {
      font-weight: 600;
      color: #1f2937;
      margin-bottom: 4px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .doc-meta {
      display: flex;
      gap: 12px;
      font-size: 12px;
      color: #6b7280;
      margin-bottom: 4px;
    }

    .doc-uploader {
      font-size: 12px;
      color: #6b7280;
    }

    .doc-actions {
      display: flex;
      justify-content: flex-end;
    }

    .btn-view {
      background: #1B5E20;
      color: white;
      border: none;
      padding: 8px 16px;
      border-radius: 6px;
      font-size: 13px;
      font-weight: 600;
      cursor: pointer;
      transition: all 0.2s ease;
      display: flex;
      align-items: center;
      gap: 4px;
    }

    .btn-view:hover:not(:disabled) {
      background: #2E7D32;
      transform: translateY(-1px);
    }

    .btn-view:disabled {
      opacity: 0.6;
      cursor: not-allowed;
    }

    .view-spinner {
      animation: spin 1s linear infinite;
    }

    /* Document Viewer Modal */
    .document-viewer-overlay {
      position: fixed;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      background: rgba(0, 0, 0, 0.8);
      display: flex;
      align-items: center;
      justify-content: center;
      z-index: 2000;
      padding: 20px;
    }

    .document-viewer-modal {
      background: white;
      border-radius: 12px;
      width: 90vw;
      height: 90vh;
      max-width: 1200px;
      display: flex;
      flex-direction: column;
      box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
    }

    .viewer-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 20px 24px;
      border-bottom: 1px solid #e5e7eb;
      background: #f9fafb;
      border-radius: 12px 12px 0 0;
    }

    .viewer-title {
      display: flex;
      align-items: center;
      gap: 12px;
    }

    .viewer-title .doc-icon {
      font-size: 24px;
    }

    .doc-details h3 {
      margin: 0 0 4px 0;
      font-size: 18px;
      font-weight: 600;
      color: #1f2937;
    }

    .doc-details p {
      margin: 0;
      font-size: 14px;
      color: #6b7280;
    }

    .btn-close-viewer {
      background: none;
      border: none;
      font-size: 24px;
      color: #6b7280;
      cursor: pointer;
      padding: 8px;
      border-radius: 6px;
      transition: background 0.2s ease;
    }

    .btn-close-viewer:hover {
      background: #e5e7eb;
    }

    .viewer-content {
      flex: 1;
      display: flex;
      align-items: center;
      justify-content: center;
      padding: 20px;
      overflow: hidden;
    }

    .image-viewer {
      width: 100%;
      height: 100%;
      display: flex;
      align-items: center;
      justify-content: center;
    }

    .document-image {
      max-width: 100%;
      max-height: 100%;
      object-fit: contain;
      border-radius: 8px;
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
    }

    .pdf-viewer {
      width: 100%;
      height: 100%;
    }

    .document-pdf {
      width: 100%;
      height: 100%;
      border-radius: 8px;
    }

    .document-info-viewer {
      text-align: center;
      max-width: 500px;
      padding: 40px;
    }

    .info-icon {
      font-size: 64px;
      margin-bottom: 20px;
      opacity: 0.5;
    }

    .document-info-viewer h3 {
      margin: 0 0 12px 0;
      font-size: 24px;
      font-weight: 600;
      color: #1f2937;
    }

    .document-info-viewer p {
      margin: 0 0 32px 0;
      color: #6b7280;
      font-size: 16px;
    }

    .doc-details-list {
      text-align: left;
      background: #f9fafb;
      border-radius: 8px;
      padding: 20px;
    }

    .detail-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 12px 0;
      border-bottom: 1px solid #e5e7eb;
    }

    .detail-item:last-child {
      border-bottom: none;
    }

    .detail-item .label {
      font-weight: 500;
      color: #374151;
    }

    .detail-item .value {
      color: #1f2937;
      font-weight: 600;
    }

    .loading-viewer {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      height: 200px;
      color: #6b7280;
    }

    .loading-spinner-large {
      font-size: 32px;
      margin-bottom: 16px;
      animation: spin 1s linear infinite;
    }

    .loading-viewer p {
      margin: 0;
      font-size: 16px;
    }

    @keyframes spin {
      from { transform: rotate(0deg); }
      to { transform: rotate(360deg); }
    }

    @media (max-width: 768px) {
      .documents-grid {
        grid-template-columns: 1fr;
      }
    }
  `]
})
export class ClaimDocumentsComponent implements OnInit {
  @Input() claimId!: number;
  
  documents = signal<ClaimDocumentResponse[]>([]);
  loading = signal(false);
  viewing = signal<number | null>(null);
  showDocumentViewer = signal(false);
  selectedDocument = signal<ClaimDocumentResponse | null>(null);

  private claimService = inject(ClaimService);
  private alertDialog = inject(AlertDialogService);

  ngOnInit(): void {
    if (this.claimId) {
      this.loadDocuments();
    }
  }

  loadDocuments(): void {
    this.loading.set(true);
    this.claimService.getClaimDocuments(this.claimId).subscribe({
      next: (docs) => {
        this.documents.set(docs);
        this.loading.set(false);
      },
      error: (err) => {
        console.error('Error loading documents:', err);
        this.loading.set(false);
      }
    });
  }

  viewDocument(doc: ClaimDocumentResponse): void {
    this.viewing.set(doc.documentId);
    this.selectedDocument.set(doc);
    
    // For images, we need to fetch the blob first to avoid CORS issues
    if (this.isImage(doc.documentName)) {
      this.claimService.downloadDocument(doc.documentId).subscribe({
        next: (blob) => {
          const imageUrl = URL.createObjectURL(blob);
          // Store the blob URL for the image
          const updatedDoc = { ...doc, blobUrl: imageUrl };
          this.selectedDocument.set(updatedDoc);
          this.showDocumentViewer.set(true);
          this.viewing.set(null);
        },
        error: (err) => {
          console.error('Error loading image:', err);
          this.viewing.set(null);
          this.alertDialog.error('Error', 'Failed to load image');
        }
      });
    } else {
      // For PDFs and other documents, show directly
      this.showDocumentViewer.set(true);
      this.viewing.set(null);
    }
  }

  closeDocumentViewer(): void {
    // Clean up blob URL if it exists
    const doc = this.selectedDocument();
    if (doc && (doc as any).blobUrl) {
      URL.revokeObjectURL((doc as any).blobUrl);
    }
    
    this.showDocumentViewer.set(false);
    this.selectedDocument.set(null);
    this.viewing.set(null);
  }

  getDocumentViewerUrl(doc: ClaimDocumentResponse): string {
    // For images, use the blob URL if available
    if (this.isImage(doc.documentName) && (doc as any).blobUrl) {
      return (doc as any).blobUrl;
    }
    
    // For PDFs, use the view endpoint (inline display)
    if (this.isPdf(doc.documentName)) {
      return `http://localhost:9090/api/v1/claims/documents/${doc.documentId}/view`;
    }
    
    // For other documents, we'll show document info
    return '';
  }

  isImage(filename: string): boolean {
    const imageExtensions = ['.jpg', '.jpeg', '.png', '.gif', '.bmp', '.webp'];
    return imageExtensions.some(ext => filename.toLowerCase().endsWith(ext));
  }

  isPdf(filename: string): boolean {
    return filename.toLowerCase().endsWith('.pdf');
  }

  isViewable(filename: string): boolean {
    return this.isImage(filename) || this.isPdf(filename);
  }

  onImageError(event: any): void {
    console.error('Image failed to load:', event);
    // You could show an error message or fallback image here
  }

  getDocumentIcon(type: string): string {
    switch (type) {
      case 'DAMAGE_PHOTO': return '📸';
      case 'FIELD_REPORT': return '📋';
      case 'CERTIFICATE': return '📜';
      case 'WEATHER_REPORT': return '🌤️';
      default: return '📄';
    }
  }

  formatDocumentType(type: string): string {
    return type.replace('_', ' ').toLowerCase().replace(/\b\w/g, l => l.toUpperCase());
  }

  formatFileSize(bytes: number): string {
    if (bytes === 0) return '0 Bytes';
    const k = 1024;
    const sizes = ['Bytes', 'KB', 'MB', 'GB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
  }

  formatDate(dateStr: string): string {
    return new Date(dateStr).toLocaleDateString();
  }
}