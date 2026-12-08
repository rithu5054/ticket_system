import React, { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { DashboardLayout } from '../../components/layout/DashboardLayout';
import { StatCard } from '../../components/common/StatCard';
import { StatusBadge, PriorityBadge, CategoryBadge } from '../../components/common/Badges';
import api from '../../api/axios';
import {
  AlertCircle,
  Clock,
  CheckCircle2,
  Flame,
  ArrowRight,
  Sparkles,
  ChevronRight
} from 'lucide-react';

export const AgentDashboard = () => {
  const [stats, setStats] = useState({ openTickets: 0, highPriorityTickets: 0, inProgressTickets: 0, resolvedTickets: 0 });
  const [urgentTickets, setUrgentTickets] = useState([]);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    fetchAgentOverview();
  }, []);

  const fetchAgentOverview = async () => {
    try {
      setLoading(true);
      const [statsRes, urgentRes] = await Promise.all([
        api.get('/tickets/stats/agent'),
        api.get('/tickets?priority=URGENT&status=OPEN&size=5'),
      ]);
      setStats(statsRes.data.data);
      setUrgentTickets(urgentRes.data.data.content);
    } catch (err) {
      console.error('Failed to load agent overview:', err);
    } finally {
      setLoading(false);
    }
  };

  return (
    <DashboardLayout title="Support Agent Command Center">
      {/* Metrics Row */}
      <div className="stat-grid">
        <StatCard
          title="Open Queue"
          value={stats.openTickets}
          icon={AlertCircle}
          color="var(--info)"
          bgColor="var(--info-light)"
        />
        <StatCard
          title="High & Urgent Priority"
          value={stats.highPriorityTickets}
          icon={Flame}
          color="var(--danger)"
          bgColor="var(--danger-light)"
        />
        <StatCard
          title="In Progress"
          value={stats.inProgressTickets}
          icon={Clock}
          color="var(--warning)"
          bgColor="var(--warning-light)"
        />
        <StatCard
          title="Resolved"
          value={stats.resolvedTickets}
          icon={CheckCircle2}
          color="var(--success)"
          bgColor="var(--success-light)"
        />
      </div>

      {/* Urgent Attention Alert Box */}
      <div className="card" style={{ marginBottom: '2rem' }}>
        <div className="card-header">
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
            <Flame size={20} color="var(--danger)" />
            <h3 className="card-title" style={{ color: 'var(--text-primary)' }}>
              Urgent Tickets Requiring Attention
            </h3>
          </div>
          <Link to="/agent/tickets" className="btn btn-secondary btn-sm">
            <span>Open All Queue</span>
            <ArrowRight size={14} />
          </Link>
        </div>

        {loading ? (
          <div style={{ textAlign: 'center', padding: '2rem 0', color: 'var(--text-muted)' }}>
            Loading urgent tickets...
          </div>
        ) : urgentTickets.length === 0 ? (
          <div style={{
            textAlign: 'center',
            padding: '2.5rem 1rem',
            backgroundColor: 'var(--bg-main)',
            borderRadius: 'var(--radius-md)'
          }}>
            <CheckCircle2 size={36} color="var(--success)" style={{ margin: '0 auto 0.75rem' }} />
            <div style={{ fontWeight: 700 }}>No urgent open tickets!</div>
            <p style={{ color: 'var(--text-secondary)', fontSize: '0.875rem' }}>
              All high-urgency items have been triaged or resolved.
            </p>
          </div>
        ) : (
          <div className="table-container">
            <table className="table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Customer</th>
                  <th>Subject</th>
                  <th>Priority</th>
                  <th>Category</th>
                  <th>Status</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {urgentTickets.map((t) => (
                  <tr
                    key={t.id}
                    className="clickable-row"
                    onClick={() => navigate(`/tickets/${t.id}`)}
                  >
                    <td style={{ fontWeight: 700 }}>#{t.id}</td>
                    <td>{t.customer?.name}</td>
                    <td style={{ fontWeight: 600 }}>{t.title}</td>
                    <td><PriorityBadge priority={t.priority} /></td>
                    <td><CategoryBadge category={t.category} /></td>
                    <td><StatusBadge status={t.status} /></td>
                    <td style={{ textAlign: 'right' }}>
                      <ChevronRight size={16} color="var(--text-muted)" />
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Workflow Quick Guide */}
      <div className="card" style={{ background: '#f8fafc', border: '1px dashed var(--border-color)' }}>
        <h4 style={{ fontSize: '1rem', fontWeight: 700, marginBottom: '0.5rem', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
          <Sparkles size={18} color="var(--primary)" />
          <span>Support Agent AI Workflow</span>
        </h4>
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', gap: '1rem', marginTop: '1rem', fontSize: '0.875rem', color: 'var(--text-secondary)' }}>
          <div>
            <strong>1. Open Ticket:</strong> Select any pending customer ticket from the queue.
          </div>
          <div>
            <strong>2. AI Triage:</strong> Click "Run AI Analysis" to automatically classify and inspect sentiment.
          </div>
          <div>
            <strong>3. Review & Edit:</strong> Review the suggested response, edit or add specific details.
          </div>
          <div>
            <strong>4. Resolve:</strong> Send the verified message and mark ticket as Resolved.
          </div>
        </div>
      </div>
    </DashboardLayout>
  );
};
