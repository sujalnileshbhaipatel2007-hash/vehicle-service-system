import { useState, type FormEvent } from 'react';
import { Navigate } from 'react-router';
import { api } from '../api';
import { useAuth } from '../auth';

export default function Login() {
  const { user, login, notice } = useAuth();
  const [mode, setMode] = useState<'in' | 'up'>('in');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  if (user) return <Navigate to="/" replace />;

  async function submit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    const f = new FormData(e.currentTarget);
    const email = String(f.get('email')), password = String(f.get('password'));
    setBusy(true); setError('');
    try {
      if (mode === 'up') await api.register(String(f.get('username')), email, password);
      await login(email, password);
    } catch (err) { setError((err as Error).message); }
    finally { setBusy(false); }
  }

  return (
    <div className="login">
      <form onSubmit={submit}>
        <h1>Garage desk</h1>
        <p>{mode === 'in' ? 'Sign in to manage job cards and billing.' : 'Create a front desk account.'}</p>
        {notice && <p className="error" role="status">{notice}</p>}
        {mode === 'up' && <label>Your name<input name="username" required /></label>}
        <label>Email<input name="email" type="email" required autoComplete="email" /></label>
        <label>Password<input name="password" type="password" required minLength={mode === 'up' ? 8 : undefined}
          maxLength={72} autoComplete={mode === 'in' ? 'current-password' : 'new-password'} /></label>
        {error && <p className="error" role="alert">{error}</p>}
        <button disabled={busy}>{busy ? 'Please wait…' : mode === 'in' ? 'Sign in' : 'Create account'}</button>
        <button type="button" className="link" onClick={() => { setMode(mode === 'in' ? 'up' : 'in'); setError(''); }}>
          {mode === 'in' ? 'New here? Create an account' : 'Have an account? Sign in'}
        </button>
      </form>
    </div>
  );
}
