import React from 'react';
import { useAuth } from '../../context/AuthContext';
import { ShieldCheck, Cpu } from 'lucide-react';

export const Navbar = ({ title }) => {
  const { user } = useAuth();

  return (
    <header className="top-navbar">
      <h1 className="page-title">{title}</h1>
      <div style={{ display: 'flex', alignItems: 'center', gap: '1.25rem' }}>
        <div style={{
          display: 'flex',
          alignItems: 'center',
          gap: '0.4rem',
          fontSize: '0.8rem',
          color: 'var(--success)',
          backgroundColor: 'var(--success-light)',
          padding: '0.3rem 0.75rem',
          borderRadius: 'var(--radius-full)',
          fontWeight: 600,
          border: '1px solid var(--success-border)'
        }}>
          <Cpu size={14} />
          <span>AI Engine Ready</span>
        </div>

        <div style={{
          fontSize: '0.825rem',
          color: 'var(--text-secondary)',
          display: 'flex',
          alignItems: 'center',
          gap: '0.4rem'
        }}>
          <ShieldCheck size={16} color="var(--primary)" />
          <span>{user?.email}</span>
        </div>
      </div>
    </header>
  );
};
