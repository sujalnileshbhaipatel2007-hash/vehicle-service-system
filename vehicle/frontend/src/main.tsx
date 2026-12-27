import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import { BrowserRouter, Navigate, NavLink, Outlet, Route, Routes } from 'react-router';
import { AuthProvider, useAuth } from './auth';
import Login from './pages/Login';
import Dashboard from './pages/Dashboard';
import Customers from './pages/Customers';
import Mechanics from './pages/Mechanics';
import Services from './pages/Services';
import Invoices from './pages/Invoices';
import './styles.css';

function Shell() {
  const { user, logout } = useAuth();
  if (!user) return <Navigate to="/login" replace />;
  return (
    <div className="shell">
      <nav>
        <strong>Garage desk</strong>
        <NavLink to="/" end>Dashboard</NavLink>
        <NavLink to="/services">Service requests</NavLink>
        <NavLink to="/customers">Customers</NavLink>
        <NavLink to="/mechanics">Mechanics</NavLink>
        <NavLink to="/invoices">Invoices</NavLink>
        <div className="who">
          <span>{user.username}<small>{user.role === 'ADMIN' ? 'Administrator' : 'Front desk'}</small></span>
          <button className="quiet" onClick={logout}>Sign out</button>
        </div>
      </nav>
      <main><Outlet /></main>
    </div>
  );
}

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route element={<Shell />}>
            <Route index element={<Dashboard />} />
            <Route path="services" element={<Services />} />
            <Route path="customers" element={<Customers />} />
            <Route path="mechanics" element={<Mechanics />} />
            <Route path="invoices" element={<Invoices />} />
          </Route>
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  </StrictMode>,
);
