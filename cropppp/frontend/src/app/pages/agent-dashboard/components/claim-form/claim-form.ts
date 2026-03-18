import { Component, OnInit, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule, FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { AgentService, SubscriptionResponse } from '../../../../services/agent.service';
import { ClaimService } from '../../../../services/claim.service';
import { AuthService } from '../../../../services/auth.service';
import { AlertDialogService } from '../../../../services/alert-dialog.service';
import { NavbarComponent } from '../../../../components/navbar/navbar.component';
import { LoadingService } from '../../../../services/loading.service';
import { AlertDialogComponent } from '../../../../components/alert-dialog/alert-dialog.component';

interface UploadedFile {
  file: File;
  documentType: string;
  preview?: string;
}

@Component({
  selector: 'app-claim-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FormsModule, RouterModule, NavbarComponent, AlertDialogComponent],
  templateUrl: './claim-form.html',
  styleUrl: './claim-form.css',
})
export class ClaimForm implements OnInit {
  claimForm: FormGroup;
  errorMessage = signal('');
  successMessage = signal('');

  subscriptions = signal<SubscriptionResponse[]>([]);
  uploadedFiles = signal<UploadedFile[]>([]);

  todayDate: string = new Date().toISOString().split('T')[0];

  documentTypes = [
    { value: 'DAMAGE_PHOTO', label: 'Damage Photo', icon: '' },
    { value: 'FIELD_REPORT', label: 'Field Report', icon: '' },
    { value: 'CERTIFICATE', label: 'Certificate', icon: '' },
    { value: 'WEATHER_REPORT', label: 'Weather Report', icon: '' },
    { value: 'OTHER', label: 'Other Document', icon: '' }
  ];

  private fb = inject(FormBuilder);
  private agentService = inject(AgentService);
  private claimService = inject(ClaimService);
  private authService = inject(AuthService);
  private alertDialog = inject(AlertDialogService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  public loadingService = inject(LoadingService);

  constructor() {
    this.claimForm = this.fb.group({
      subscriptionId: [null, Validators.required],
      claimAmount: [0, [Validators.required, Validators.min(0)]],
      damageType: ['', Validators.required],
      damageDescription: ['', Validators.required],
      damageDate: ['', Validators.required],
      incidentLocation: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    this.loadSubscriptions();

    this.route.params.subscribe(params => {
      if (params['subId']) {
        this.claimForm.patchValue({ subscriptionId: Number(params['subId']) });
      }
    });

    this.route.queryParams.subscribe(params => {
      if (params['subId']) {
        this.claimForm.patchValue({ subscriptionId: Number(params['subId']) });
      }
    });
  }

  loadSubscriptions(): void {
    const isFarmer = this.authService.hasRole('FARMER');
    const loadObservable = isFarmer ?
      this.agentService.getFarmerSubscriptions(this.authService.userId()!) :
      this.agentService.getAgentSubscriptions();

    loadObservable.subscribe({
      next: (data) => {
        // Only show active subscriptions for new claims
        this.subscriptions.set(data.filter(s => s.status === 'ACTIVE'));
      },
      error: (err) => console.error('Error loading subscriptions:', err)
    });
  }

  onSubmit(): void {
    if (this.claimForm.invalid) {
      Object.keys(this.claimForm.controls).forEach(key => {
        this.claimForm.get(key)?.markAsTouched();
      });
      this.alertDialog.error(
        'Form Incomplete',
        'Please fill all required claim details before submitting.'
      );
      return;
    }

    this.loadingService.show();
    this.errorMessage.set('');

    const claimData = this.claimForm.value;
    const files = this.uploadedFiles().map(uf => uf.file);
    const documentTypes = this.uploadedFiles().map(uf => uf.documentType);

    // Use appropriate service method based on whether files are uploaded
    const submitObservable = files.length > 0 
      ? this.claimService.fileClaimWithDocuments(claimData, files, documentTypes)
      : this.claimService.fileClaim(claimData);

    submitObservable.subscribe({
      next: async () => {
        this.loadingService.hide();
        await this.alertDialog.success(
          'Claim Filed Successfully!',
          'Your claim has been submitted and assigned for investigation. You will receive updates on the progress.'
        );
        const redirectUrl = this.authService.hasRole('FARMER') ? '/farmer/dashboard' : '/agent/dashboard';
        this.router.navigate([redirectUrl], { queryParams: { tab: 'claims' } });
      },
      error: async (err) => {
        this.loadingService.hide();
        await this.alertDialog.error(
          'Claim Submission Failed',
          err.error?.message || 'Failed to file claim. Please check your details and try again.'
        );
      }
    });
  }

  onFileSelected(event: any): void {
    const files = event.target.files;
    if (!files || files.length === 0) return;

    for (let i = 0; i < files.length; i++) {
      const file = files[i];
      
      // Validate file
      if (!this.validateFile(file)) continue;

      const uploadedFile: UploadedFile = {
        file: file,
        documentType: 'DAMAGE_PHOTO' // Default type
      };

      // Create preview for images
      if (file.type.startsWith('image/')) {
        const reader = new FileReader();
        reader.onload = (e) => {
          uploadedFile.preview = e.target?.result as string;
          this.uploadedFiles.update(files => [...files, uploadedFile]);
        };
        reader.readAsDataURL(file);
      } else {
        this.uploadedFiles.update(files => [...files, uploadedFile]);
      }
    }

    // Reset file input
    event.target.value = '';
  }

  triggerFileInput(): void {
    const fileInput = document.getElementById('fileInput') as HTMLInputElement;
    fileInput?.click();
  }

  validateFile(file: File): boolean {
    const maxSize = 10 * 1024 * 1024; // 10MB
    const allowedTypes = ['image/jpeg', 'image/jpg', 'image/png', 'application/pdf', 
                         'application/msword', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document'];

    if (file.size > maxSize) {
      this.alertDialog.error(
        'File Too Large',
        `File "${file.name}" is too large. Maximum size allowed is 10MB.`
      );
      return false;
    }

    if (!allowedTypes.includes(file.type)) {
      this.alertDialog.error(
        'Invalid File Type',
        `File "${file.name}" has unsupported format.\n\nAllowed formats: JPG, PNG, PDF, DOC, DOCX`
      );
      return false;
    }

    return true;
  }

  removeFile(index: number): void {
    this.uploadedFiles.update(files => files.filter((_, i) => i !== index));
  }

  updateDocumentType(index: number, type: string): void {
    this.uploadedFiles.update(files => {
      const updated = [...files];
      updated[index].documentType = type;
      return updated;
    });
  }

  getFileIcon(file: File): string {
    return '';
  }

  formatFileSize(bytes: number): string {
    if (bytes === 0) return '0 Bytes';
    const k = 1024;
    const sizes = ['Bytes', 'KB', 'MB', 'GB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
  }

  isFieldInvalid(fieldName: string): boolean {
    const field = this.claimForm.get(fieldName);
    return !!(field && field.invalid && field.touched);
  }

  goBack(): void {
    if (this.authService.hasRole('FARMER')) {
      this.router.navigate(['/farmer/dashboard']);
    } else {
      this.router.navigate(['/agent/dashboard']);
    }
  }
}
