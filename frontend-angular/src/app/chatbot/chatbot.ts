import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MarkdownComponent } from 'ngx-markdown';
import { ChatbotService } from '../services/chatbot.service';

interface Message {
  role: 'user' | 'bot';
  text: string;
}

@Component({
  selector: 'app-chatbot',
  imports: [FormsModule, MarkdownComponent],
  templateUrl: './chatbot.html'
})
export class Chatbot {
  private chatbotService = inject(ChatbotService);

  messages = signal<Message[]>([]);
  busy = signal(false);
  query = '';

  async send() {
    const question = this.query.trim();
    if (!question || this.busy()) return;
    this.query = '';
    this.busy.set(true);
    this.messages.update((list) => [...list, { role: 'user', text: question }, { role: 'bot', text: '' }]);
    try {
      await this.chatbotService.askStream(question, (token) => this.append(token));
    } catch (e) {
      this.append(`**Erreur :** ${(e as Error).message}`);
    } finally {
      this.busy.set(false);
    }
  }

  private append(token: string) {
    this.messages.update((list) => {
      const copy = [...list];
      const last = copy[copy.length - 1];
      copy[copy.length - 1] = { ...last, text: last.text + token };
      return copy;
    });
  }
}
