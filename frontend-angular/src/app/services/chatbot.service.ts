import { Injectable } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class ChatbotService {
  private host = 'http://localhost:8888';

  async askStream(query: string, onToken: (token: string) => void): Promise<void> {
    const response = await fetch(`${this.host}/chatStream?query=${encodeURIComponent(query)}`, {
      headers: { Accept: 'text/event-stream' }
    });
    if (!response.ok || !response.body) {
      throw new Error(`Erreur ${response.status}`);
    }
    const reader = response.body.getReader();
    const decoder = new TextDecoder();
    let buffer = '';
    while (true) {
      const { done, value } = await reader.read();
      if (done) break;
      buffer += decoder.decode(value, { stream: true }).replace(/\r\n/g, '\n');
      let end = buffer.indexOf('\n\n');
      while (end >= 0) {
        const block = buffer.slice(0, end);
        buffer = buffer.slice(end + 2);
        const token = block
          .split('\n')
          .filter((line) => line.startsWith('data:'))
          .map((line) => line.slice(5))
          .join('\n');
        onToken(token);
        end = buffer.indexOf('\n\n');
      }
    }
  }
}
