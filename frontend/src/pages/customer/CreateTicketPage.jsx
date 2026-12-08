import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { DashboardLayout } from '../../components/layout/DashboardLayout';
import api from '../../api/axios';
import { PlusCircle, ArrowLeft, AlertCircle } from 'lucide-react';

export const CreateTicketPage = () => {
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [category, setCategory] = useState('GENERAL');
  const [priority, setPriority] = useState('MEDIUM');
  const [loading, setLoading] = useState(false);
  const [errorMsg, setErrorMsg] = useState('');
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setErrorMsg('');

    if (title.trim().length < 5) {
      setErrorMsg('Ticket title must be at least 5 characters long.');
      return;
    }

    if (description.trim().length < 10) {
      setErrorMsg('Please describe your issue in at least 10 characters.');
      return;
    }

    setLoading(true);
    try {
      const res = await api.post('/tickets', {
        title,
        description,
        category,
        priority
      });
      const createdTicket = res.data.data;
      navigate(`/tickets/${createdTicket.id}`);
    } catch (err) {
      const msg = err.response?.data?.message || 'Failed to create ticket. Please verify inputs.';
      setErrorMsg(msg);
    } finally {
      setLoading(false);
    }
  };

  return (
    <DashboardLayout title="Create Support Ticket">
      <div style={{ maxWidth: '780px', margin: '0 auto' }}>
        <button
          onClick={() => navigate(-1)}
          className="btn btn-secondary btn-sm"
          style={{ marginBottom: '1.25rem' }}
        >
          <ArrowLeft size={16} />
          <span>Back to Dashboard</span>
        </button>

        <div className="card">
          <div style={{ marginBottom: '1.5rem', borderBottom: '1px solid var(--border-color)', paddingBottom: '1rem' }}>
            <h2 style={{ fontSize: '1.35rem', fontWeight: 800 }}>Submit a New Request</h2>
            <p style={{ color: 'var(--text-secondary)', fontSize: '0.9rem', marginTop: '0.25rem' }}>
              Please provide clear details. Our AI engine will assist the support team in expediting your inquiry.
            </p>
          </div>

          {errorMsg && (
            <div style={{
              display: 'flex',
              alignItems: 'center',
              gap: '0.5rem',
              backgroundColor: 'var(--danger-light)',
              color: 'var(--danger)',
              border: '1px solid var(--danger-border)',
              padding: '0.75rem 1rem',
              borderRadius: 'var(--radius-md)',
              marginBottom: '1.25rem',
              fontSize: '0.875rem'
            }}>
              <AlertCircle size={16} flexShrink={0} />
              <span>{errorMsg}</span>
            </div>
          )}

          <form onSubmit={handleSubmit}>
            <div className="form-group">
              <label className="form-label">Subject / Issue Summary *</label>
              <input
                type="text"
                required
                className="form-control"
                placeholder="e.g. Charged twice for monthly subscription, Cannot export CSV"
                value={title}
                onChange={(e) => setTitle(e.target.value)}
              />
            </div>

            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
              <div className="form-group">
                <label className="form-label">Category</label>
                <select
                  className="form-control"
                  value={category}
                  onChange={(e) => setCategory(e.target.value)}
                >
                  <option value="GENERAL">General Inquiry</option>
                  <option value="TECHNICAL">Technical Issue / Bug</option>
                  <option value="BILLING">Billing & Payment</option>
                  <option value="ACCOUNT">Account & Authentication</option>
                  <option value="FEATURE_REQUEST">Feature Request</option>
                </select>
              </div>

              <div className="form-group">
                <label className="form-label">Urgency / Priority</label>
                <select
                  className="form-control"
                  value={priority}
                  onChange={(e) => setPriority(e.target.value)}
                >
                  <option value="LOW">Low (General question, no time sensitivity)</option>
                  <option value="MEDIUM">Medium (Normal business impact)</option>
                  <option value="HIGH">High (Major function impaired, billing issue)</option>
                  <option value="URGENT">Urgent (System outage, critical blocker)</option>
                </select>
              </div>
            </div>

            <div className="form-group">
              <label className="form-label">Detailed Description *</label>
              <textarea
                required
                className="form-control"
                style={{ minHeight: '160px' }}
                placeholder="Please describe the issue, relevant error codes, account email, or steps to reproduce..."
                value={description}
                onChange={(e) => setDescription(e.target.value)}
              />
            </div>

            <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.75rem', marginTop: '1.5rem' }}>
              <button
                type="button"
                onClick={() => navigate(-1)}
                className="btn btn-secondary"
              >
                Cancel
              </button>
              <button
                type="submit"
                disabled={loading}
                className="btn btn-primary"
              >
                {loading ? 'Submitting...' : 'Submit Support Ticket'}
              </button>
            </div>
          </form>
        </div>
      </div>
    </DashboardLayout>
  );
};
