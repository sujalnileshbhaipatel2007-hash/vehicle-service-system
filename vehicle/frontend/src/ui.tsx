import { useCallback, useEffect, useRef, useState, type FormEvent, type ReactNode } from 'react';

export const inr = (n: number) => new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' }).format(n);
export const statusOf = (s: string | null) => (s?.trim() || 'PENDING').toUpperCase().replace(/ /g, '_');
export const label = (s: string) => s.charAt(0) + s.slice(1).toLowerCase().replace(/_/g, ' ');

const cache = new Map<unknown, unknown>();
export const clearCache = () => cache.clear();
export const prime = <T,>(load: () => Promise<T>, data: T) => { cache.set(load, data); };

export function useLoad<T>(load: () => Promise<T>) {
  const [data, setData] = useState<T | undefined>(() => cache.get(load) as T | undefined);
  const [error, setError] = useState('');
  const fn = useRef(load);
  const reload = useCallback(async () => {
    setError('');
    try {
      const fresh = await fn.current();
      cache.set(fn.current, fresh);
      setData(fresh);
    } catch (e) { setError((e as Error).message); }
  }, []);
  useEffect(() => { void reload(); }, [reload]);
  return { data, error, reload };
}

export function Loaded<T>({ data, error, reload, children }:
                          { data: T | undefined; error: string; reload: () => void; children: (d: T) => ReactNode }) {
  if (error) return <div className="state error" role="alert"><p>{error}</p><button onClick={reload}>Try again</button></div>;
  if (data === undefined) return <p className="state" role="status">Loading…</p>;
  return <>{children(data)}</>;
}

export const Empty = ({ children }: { children: ReactNode }) => <p className="state">{children}</p>;

export const Plate = ({ no }: { no: string }) => <span className="plate"><i>IND</i>{no.toUpperCase()}</span>;
export const Badge = ({ status }: { status: string }) => <span className={`badge ${status}`}>{label(status)}</span>;

export const Header = ({ title, children }: { title: string; children?: ReactNode }) =>
    <header className="page-head"><h1>{title}</h1>{children}</header>;

/** A dialog that submits, shows the server's error in place, and closes on success. */
export function FormDialog({ title, action, onSubmit, onClose, children }:
                           { title: string; action: string; onSubmit: (f: FormData) => Promise<unknown>; onClose: () => void; children: ReactNode }) {
  const ref = useRef<HTMLDialogElement>(null);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  useEffect(() => { if (!ref.current?.open) ref.current?.showModal(); }, []);
  async function submit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setBusy(true); setError('');
    try { await onSubmit(new FormData(e.currentTarget)); onClose(); }
    catch (err) { setError((err as Error).message); setBusy(false); }
  }
  return (
      <dialog ref={ref} onClose={onClose}>
        <form onSubmit={submit}>
          <h2>{title}</h2>
          {children}
          {error && <p className="error" role="alert">{error}</p>}
          <div className="actions">
            <button type="button" className="quiet" onClick={onClose}>Cancel</button>
            <button disabled={busy}>{busy ? 'Saving…' : action}</button>
          </div>
        </form>
      </dialog>
  );
}