import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { DashboardLayout } from '../../components/layout/DashboardLayout';
import { AIAnalysisCard } from '../../components/ticket/AIAnalysisCard';
import { StatusBadge, PriorityBadge, CategoryBadge } from '../../components/common/Badges';
import { useAuth } from '../../context/AuthContext';
import api from '../../api/axios';
import {
  ArrowLeft,
  Send,
  CheckCircle,
  AlertCircle,
  Clock,
  User,
  ShieldAlert
} from 'lucide-react';

export const TicketDetailPage = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user, isCustomer, isAgent, isAdmin } = useAuth();

  const [ticket, setTicket] = useState(null);
  const [messages, setMessages] = useState([]);
  const [analysis, setAnalysis] = useState(null);
  const [replyText, setReplyText] = useState('');

  const [loading, setLoading] = useState(true);
  const [sendingMessage, setSendingMessage] = useState(false);
  const [aiLoading, setAiLoading] = useState(false);
  const [errorMsg, setErrorMsg] = useState('');
  const [successMsg, setSuccessMsg] = useState('');

  const canManageTicket = isAgent || isAdmin;

  useEffect(() => {
    fetchTicketData();
  }, [id]);

  const fetchTicketData = async () => {
    try {
      setLoading(true);
      setErrorMsg('');

      // 1. Fetch Ticket details
      const ticketRes = await api.get(`/tickets/${id}`);
      setTicket(ticketRes.data.data);

      // 2. Fetch Messages
      const messagesRes = await api.get(`/tickets/${id}/messages`);
      setMessages(messagesRes.data.data);

      // 3. If Agent or Admin, try fetching existing AI Analysis
      if (canManageTicket && ticketRes.data.data.hasAiAnalysis) {
        try {
          const aiRes = await api.get(`/tickets/${id}/analysis`);
          setAnalysis(aiRes.data.data);
        } catch (e) {
          // No analysis generated yet, that's okay
        }
      }
    } catch (err) {
      setErrorMsg(err.response?.data?.message || 'Failed to load ticket details.');
    } finally {
      setLoading(false);
    }
  };

  // Agent triggers AI analysis
  const handleRunAI = async () => {
    try {
      setAiLoading(true);
      const res = await api.post(`/tickets/${id}/analyze`);
      setAnalysis(res.data.data);
      setSuccessMsg('AI Intelligence report generated successfully.');
      setTimeout(() => setSuccessMsg(''), 4000);
    } catch (err) {
      setErrorMsg(err.response?.data?.message || 'Failed to run AI analysis.');
    } finally {
      setAiLoading(false);
    }
  };

  // Copy AI response into human agent reply textarea for review & edit
  const handleApplyAiResponse = (suggestedText) => {
    setReplyText(suggestedText);
    const textarea = document.getElementById('reply-textarea');
    if (textarea) {
      textarea.scrollIntoView({ behavior: 'smooth' });
      textarea.focus();
    }
  };

  // Send human reply (Agent or Customer)
  const handleSendMessage = async (e) => {
    e.preventDefault();
    if (!replyText.trim()) return;

    try {
      setSendingMessage(true);
      const res = await api.post(`/tickets/${id}/messages`, { message: replyText });
      setMessages((prev) => [...prev, res.data.data]);
      setReplyText('');

      // Refresh ticket metadata (e.g. status may have transitioned to IN_PROGRESS)
      const updatedTicket = await api.get(`/tickets/${id}`);
      setTicket(updatedTicket.data.data);
    } catch (err) {
      setErrorMsg(err.response?.data?.message || 'Failed to send message.');
    } finally {
      setSendingMessage(false);
    }
  };

  // Agent status change
  const handleStatusChange = async (newStatus) => {
    try {
      const res = await api.put(`/tickets/${id}`, { status: newStatus });
      setTicket(res.data.data);
      setSuccessMsg(`Ticket status updated to ${newStatus}.`);
      setTimeout(() => setSuccessMsg(''), 3000);
    } catch (err) {
      setErrorMsg(err.response?.data?.message || 'Failed to update status.');
    }
  };

  // Agent priority change
  const handlePriorityChange = async (newPriority) => {
    try {
      const res = await api.put(`/tickets/${id}`, { priority: newPriority });
      setTicket(res.data.data);
    } catch (err) {
      setErrorMsg(err.response?.data?.message || 'Failed to update priority.');
    }
  };

  if (loading) {
    return (
      <DashboardLayout title="Ticket Details">
        <div style={{ textAlign: 'center', padding: '4rem 0', color: 'var(--text-muted)' }}>
          Loading ticket details...
        </div>
      </DashboardLayout>
    );
  }

  if (!ticket) {
    return (
      <DashboardLayout title="Ticket Details">
        <div className="card" style={{ textAlign: 'center', padding: '3rem' }}>
          <AlertCircle size={40} color="var(--danger)" style={{ margin: '0 auto 1rem' }} />
          <h3>Ticket Not Found</h3>
          <p style={{ color: 'var(--text-secondary)', marginTop: '0.5rem' }}>
            {errorMsg || 'The requested ticket could not be found or you do not have permission to view it.'}
          </p>
          <button onClick={() => navigate(-1)} className="btn btn-secondary btn-sm" style={{ marginTop: '1.5rem' }}>
            Go Back
          </button>
        </div>
      </DashboardLayout>
    );
  }

  return (
    <DashboardLayout title={`Ticket #${ticket.id}`}>
      {/* Back Button */}
      <button
        onClick={() => navigate(-1)}
        className="btn btn-secondary btn-sm"
        style={{ marginBottom: '1.25rem' }}
      >
        <ArrowLeft size={16} />
        <span>Back</span>
      </button>

      {/* Feedback Alerts */}
      {successMsg && (
        <div style={{
          backgroundColor: 'var(--success-light)',
          color: '#065f46',
          border: '1px solid var(--success-border)',
          padding: '0.75rem 1rem',
          borderRadius: 'var(--radius-md)',
          marginBottom: '1.25rem',
          fontSize: '0.875rem'
        }}>
          {successMsg}
        </div>
      )}

      {errorMsg && (
        <div style={{
          backgroundColor: 'var(--danger-light)',
          color: 'var(--danger)',
          border: '1px solid var(--danger-border)',
          padding: '0.75rem 1rem',
          borderRadius: 'var(--radius-md)',
          marginBottom: '1.25rem',
          fontSize: '0.875rem'
        }}>
          {errorMsg}
        </div>
      )}

      {/* Main Ticket Card Header */}
      <div className="card" style={{ marginBottom: '1.75rem' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', flexWrap: 'wrap', gap: '1rem', borderBottom: '1px solid var(--border-color)', paddingBottom: '1.25rem', marginBottom: '1.25rem' }}>
          <div>
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '0.5rem' }}>
              <span style={{ fontSize: '0.85rem', fontWeight: 700, color: 'var(--text-muted)' }}>TICKET #{ticket.id}</span>
              <StatusBadge status={ticket.status} />
              <PriorityBadge priority={ticket.priority} />
              <CategoryBadge category={ticket.category} />
            </div>
            <h2 style={{ fontSize: '1.4rem', fontWeight: 800, color: 'var(--text-primary)' }}>
              {ticket.title}
            </h2>
            <div style={{ display: 'flex', alignItems: 'center', gap: '1.25rem', fontSize: '0.825rem', color: 'var(--text-secondary)', marginTop: '0.5rem', flexWrap: 'wrap' }}>
              <span style={{ display: 'flex', alignItems: 'center', gap: '0.35rem' }}>
                <User size={14} />
                <strong>Customer:</strong> {ticket.customer?.name} ({ticket.customer?.email})
              </span>
              <span style={{ display: 'flex', alignItems: 'center', gap: '0.35rem' }}>
                <Clock size={14} />
                <strong>Created:</strong> {new Date(ticket.createdAt).toLocaleString()}
              </span>
            </div>
          </div>

          {/* Support Agent Quick Controls */}
          {canManageTicket && (
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem', flexWrap: 'wrap' }}>
              <select
                className="filter-select"
                value={ticket.status}
                onChange={(e) => handleStatusChange(e.target.value)}
                style={{ fontWeight: 600 }}
              >
                <option value="OPEN">Status: OPEN</option>
                <option value="IN_PROGRESS">Status: IN PROGRESS</option>
                <option value="RESOLVED">Status: RESOLVED</option>
                <option value="CLOSED">Status: CLOSED</option>
              </select>

              <select
                className="filter-select"
                value={ticket.priority}
                onChange={(e) => handlePriorityChange(e.target.value)}
              >
                <option value="LOW">Priority: LOW</option>
                <option value="MEDIUM">Priority: MEDIUM</option>
                <option value="HIGH">Priority: HIGH</option>
                <option value="URGENT">Priority: URGENT</option>
              </select>

              {ticket.status !== 'RESOLVED' && (
                <button
                  onClick={() => handleStatusChange('RESOLVED')}
                  className="btn btn-sm"
                  style={{ backgroundColor: 'var(--success)', color: 'white' }}
                >
                  <CheckCircle size={15} />
                  <span>Mark Resolved</span>
                </button>
              )}
            </div>
          )}
        </div>

        {/* Customer Original Issue Description */}
        <div>
          <div style={{ fontSize: '0.75rem', fontWeight: 700, color: 'var(--text-muted)', textTransform: 'uppercase', letterSpacing: '0.04em', marginBottom: '0.5rem' }}>
            Customer Description
          </div>
          <div style={{
            backgroundColor: 'var(--bg-main)',
            padding: '1.25rem',
            borderRadius: 'var(--radius-md)',
            border: '1px solid var(--border-color)',
            fontSize: '0.95rem',
            lineHeight: 1.6,
            whiteSpace: 'pre-wrap'
          }}>
            {ticket.description}
          </div>
        </div>
      </div>

      {/* Agent-Only AI Intelligence Section */}
      {canManageTicket && (
        <AIAnalysisCard
          analysis={analysis}
          loading={aiLoading}
          onAnalyze={handleRunAI}
          onApplyResponse={handleApplyAiResponse}
          canAnalyze={true}
        />
      )}

      {/* Conversation Thread */}
      <div className="card" style={{ marginBottom: '1.75rem' }}>
        <h3 className="card-title" style={{ marginBottom: '1rem' }}>
          Conversation Thread ({messages.length} message{messages.length !== 1 ? 's' : ''})
        </h3>

        {messages.length === 0 ? (
          <div style={{ textAlign: 'center', padding: '2rem 0', color: 'var(--text-muted)', fontSize: '0.9rem' }}>
            No messages yet. Send a response below to start the conversation.
          </div>
        ) : (
          <div className="conversation-timeline">
            {messages.map((m) => {
              const isSenderAgent = m.sender?.role === 'ROLE_AGENT' || m.sender?.role === 'ROLE_ADMIN';
              return (
                <div
                  key={m.id}
                  className={`message-bubble ${isSenderAgent ? 'agent' : 'customer'}`}
                >
                  <div className="message-header">
                    <div className="message-sender">
                      {m.sender?.name} {isSenderAgent ? '(Support)' : '(Customer)'}
                    </div>
                    <div>{new Date(m.createdAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}</div>
                  </div>
                  <div className="message-body">{m.message}</div>
                </div>
              );
            })}
          </div>
        )}

        {/* Response Input Box */}
        <form onSubmit={handleSendMessage} style={{ marginTop: '1.5rem', borderTop: '1px solid var(--border-color)', paddingTop: '1.25rem' }}>
          <div className="form-group">
            <label className="form-label" htmlFor="reply-textarea">
              {canManageTicket ? 'Agent Response (Review/Edit before sending):' : 'Add Reply:'}
            </label>
            <textarea
              id="reply-textarea"
              required
              className="form-control"
              style={{ minHeight: '120px' }}
              placeholder={canManageTicket ? 'Write a verified response to the customer (or paste from AI suggested response above)...' : 'Write your response or question here...'}
              value={replyText}
              onChange={(e) => setReplyText(e.target.value)}
            />
          </div>

          <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.75rem' }}>
            <button
              type="submit"
              disabled={sendingMessage || !replyText.trim()}
              className="btn btn-primary"
            >
              <Send size={16} />
              <span>{sendingMessage ? 'Sending...' : 'Send Message'}</span>
            </button>
          </div>
        </form>
      </div>
    </DashboardLayout>
  );
};
