import { StrictMode, useState } from 'react';
import { createRoot } from 'react-dom/client';

function App() {
  const [message, setMessage] = useState('');
  const [answer, setAnswer] = useState('');
  const [error, setError] = useState('');
  const [pending, setPending] = useState(false);

  async function ask(event) {
    event.preventDefault();
    if (pending || !message.trim()) return;
    setPending(true);
    setAnswer('');
    setError('');
    try {
      const response = await fetch('/api/chat', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ message: message.trim() }),
      });
      if (!response.ok) throw new Error();
      const result = await response.json();
      setAnswer(result.answer);
    } catch {
      setError('Le chatbot est indisponible. Réessayez dans un instant.');
    } finally {
      setPending(false);
    }
  }

  return (
    <main>
      <h1>Assistant des virements</h1>
      <form onSubmit={ask}>
        <label htmlFor="question">Votre question sur les bénéficiaires ou les virements</label>
        <textarea id="question" value={message} maxLength={1000} required
          onChange={(event) => setMessage(event.target.value)} />
        <button disabled={pending || !message.trim()}>Envoyer</button>
      </form>
      <div role="status">{pending ? 'Réponse en cours…' : answer}</div>
      {error && <p role="alert">{error}</p>}
    </main>
  );
}

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <App />
  </StrictMode>,
);
