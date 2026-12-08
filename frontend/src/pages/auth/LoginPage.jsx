import React, { useState } from 'react';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { Sparkles, ArrowRight, Lock, Mail, AlertCircle, Cpu } from 'lucide-react';
import '../../index.css'; // ensure global css is loaded

export const LoginPage = () => {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [errorMsg, setErrorMsg] = useState('');
  const { login, loading } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  const from = location.state?.from?.pathname || null;

  const handleSubmit = async (e) => {
    e.preventDefault();
    setErrorMsg('');

    const res = await login(email, password);
    if (res.success) {
      if (from) {
        navigate(from, { replace: true });
      } else if (res.user.role === 'ROLE_AGENT') {
        navigate('/agent/dashboard', { replace: true });
      } else if (res.user.role === 'ROLE_ADMIN') {
        navigate('/admin/dashboard', { replace: true });
      } else {
        navigate('/customer/dashboard', { replace: true });
      }
    } else {
      setErrorMsg(res.message);
    }
  };

  const fillDemo = (demoEmail, demoPass) => {
    setEmail(demoEmail);
    setPassword(demoPass);
    setErrorMsg('');
  };

  return (
    <div className="login-container">
      {/* Animated Background Elements */}
      <div className="bg-shape shape-1"></div>
      <div className="bg-shape shape-2"></div>
      <div className="bg-shape shape-3"></div>

      <div className="glass-card">
        {/* Header */}
        <div style={{ textAlign: 'center', marginBottom: '2.5rem', position: 'relative' }}>
          <div className="logo-icon-wrapper">
            <Cpu size={28} className="logo-icon" />
            <Sparkles size={14} className="sparkle-icon" />
          </div>
          <h2 className="brand-title">TicketAI</h2>
          <p className="brand-subtitle">
            Next-Gen Customer Intelligence
          </p>
        </div>

        {/* Error Alert */}
        {errorMsg && (
          <div className="error-banner">
            <AlertCircle size={18} flexShrink={0} />
            <span>{errorMsg}</span>
          </div>
        )}

        {/* Login Form */}
        <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
          <div className="input-wrapper">
            <label className="input-label">Email Address</label>
            <div className="input-icon-group">
              <Mail size={18} className="input-icon" />
              <input
                type="email"
                required
                className="glass-input"
                placeholder="name@company.com"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
              />
            </div>
          </div>

          <div className="input-wrapper">
            <label className="input-label">Password</label>
            <div className="input-icon-group">
              <Lock size={18} className="input-icon" />
              <input
                type="password"
                required
                className="glass-input"
                placeholder="••••••••"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
              />
            </div>
          </div>

          <button
            type="submit"
            disabled={loading}
            className="btn-glass-primary"
            style={{ marginTop: '1rem' }}
          >
            {loading ? 'Authenticating...' : 'Sign In'}
            {!loading && <ArrowRight size={18} className="btn-icon" />}
          </button>
        </form>

        {/* 1-Click Quick Demo Accounts */}
        <div className="demo-accounts-section">
          <div className="demo-title">
            <span>Or Quick Login As</span>
          </div>
          <div className="demo-grid">
            <button type="button" onClick={() => fillDemo('customer@ticketsystem.com', 'Customer@123')} className="btn-demo">
              Customer
            </button>
            <button type="button" onClick={() => fillDemo('agent@ticketsystem.com', 'Agent@123')} className="btn-demo">
              Agent
            </button>
            <button type="button" onClick={() => fillDemo('admin@ticketsystem.com', 'Admin@123')} className="btn-demo">
              Admin
            </button>
          </div>
        </div>

        {/* Register Link */}
        <div className="register-link-container">
          New to TicketAI?{' '}
          <Link to="/register" className="register-link">
            Create an account
          </Link>
        </div>
      </div>
    </div>
  );
};
