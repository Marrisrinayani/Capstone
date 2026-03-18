import { Injectable, signal, computed, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';

export type Language = 'en' | 'te';

@Injectable({
  providedIn: 'root'
})
export class TranslationService {
  private http = inject(HttpClient);
  
  private currentLanguageSignal = signal<Language>('en');
  private translationsSignal = signal<Record<string, string>>({});

  readonly currentLanguage = this.currentLanguageSignal.asReadonly();
  readonly translations = this.translationsSignal.asReadonly();

  constructor() {
    this.loadTranslations('en');
  }

  async setLanguage(lang: Language) {
    if (this.currentLanguageSignal() === lang) return;
    await this.loadTranslations(lang);
    this.currentLanguageSignal.set(lang);
  }

  private async loadTranslations(lang: Language) {
    try {
      const data = await firstValueFrom(this.http.get<Record<string, string>>(`/i18n/${lang}.json`));
      this.translationsSignal.set(data);
    } catch (error) {
      console.error(`Could not load translations for language ${lang}`, error);
    }
  }

  translate(key: string): string {
    const translation = this.translationsSignal()[key];
    if (!translation) {
      // Fallback: convert key to readable text for better UX if loading fails
      return key.split('_').map(word => word.charAt(0).toUpperCase() + word.slice(1)).join(' ');
    }
    return translation;
  }
}
