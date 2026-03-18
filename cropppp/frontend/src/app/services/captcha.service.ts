import { Injectable, signal } from '@angular/core';

export interface CaptchaChallenge {
  code: string;
  displayCode: string; // For visual styling
  id: string;
}

@Injectable({
  providedIn: 'root'
})
export class CaptchaService {
  private currentChallenge = signal<CaptchaChallenge | null>(null);

  readonly challenge = this.currentChallenge.asReadonly();

  generateChallenge(): CaptchaChallenge {
    const code = this.generateRandomCode();
    const challenge: CaptchaChallenge = {
      code: code,
      displayCode: this.styleCode(code),
      id: this.generateId()
    };

    this.currentChallenge.set(challenge);
    return challenge;
  }

  validateAnswer(userInput: string, challengeId: string): boolean {
    const challenge = this.currentChallenge();
    if (!challenge || challenge.id !== challengeId) {
      return false;
    }
    // Case-insensitive comparison
    return challenge.code.toLowerCase() === userInput.toLowerCase().trim();
  }

  refreshChallenge(): CaptchaChallenge {
    return this.generateChallenge();
  }

  private generateRandomCode(): string {
    // Mix of letters and numbers, avoiding confusing characters (0, O, I, l, 1)
    const chars = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789';
    let result = '';
    
    for (let i = 0; i < 6; i++) {
      result += chars.charAt(Math.floor(Math.random() * chars.length));
    }
    
    return result;
  }

  private styleCode(code: string): string {
    // Add some visual styling to make it look like a CAPTCHA
    return code.split('').map((char) => {
      // Add random rotation and spacing
      const rotation = (Math.random() - 0.5) * 30; // -15 to +15 degrees
      const fontSize = 0.9 + Math.random() * 0.2; // 0.9 to 1.1 scale
      const color = this.getRandomColor();
      
      return `<span style="
        display: inline-block;
        transform: rotate(${rotation}deg) scale(${fontSize});
        color: ${color};
        margin: 0 ${Math.random() * 3}px;
        font-weight: ${Math.random() > 0.5 ? 'bold' : 'normal'};
      ">${char}</span>`;
    }).join('');
  }

  private getRandomColor(): string {
    const colors = [
      '#2E7D32', '#1B5E20', '#388E3C', '#4CAF50',
      '#1976D2', '#1565C0', '#0D47A1', '#2196F3',
      '#7B1FA2', '#6A1B9A', '#4A148C', '#9C27B0',
      '#D32F2F', '#C62828', '#B71C1C', '#F44336'
    ];
    return colors[Math.floor(Math.random() * colors.length)];
  }

  private generateId(): string {
    return Math.random().toString(36).substring(2, 15) + 
           Math.random().toString(36).substring(2, 15);
  }
}