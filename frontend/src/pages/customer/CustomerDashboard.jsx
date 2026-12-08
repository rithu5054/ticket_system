import React, { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { DashboardLayout } from '../../components/layout/DashboardLayout';
import { StatCard } from '../../components/common/StatCard';
import { StatusBadge, PriorityBadge, CategoryBadge } from '../../components/common/Badges';
import api from '../../api/axios';
import {
  Ticket,
  Clock,
  CheckCircle2,
  AlertCircle,
  PlusCircle,
  ChevronRight,
  ArrowRight
} from 'lucide-react';

export const CustomerDashboard = () => {
  const [stats, setStats] = useState({ totalTickets: 0, openTickets: 0, inProgressTickets: 0, resolvedTickets: 0 });
  const [recentTickets, setRecentTickets] = useState([]);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    fetchDashboardData();
  }, []);

  const fetchDashboardData = async () => {
    try {
      setLoading(true);
      const [statsRes, recentRes] = await Promise.all([
        api.get('/tickets/stats/customer'),
        api.get('/tickets/recent'),
      ]);
      setStats(statsRes.data.data);
      setRecentTickets(recentRes.data.data);
    } catch (err) {
      console.error('Failed to load customer dashboard data:', err);
    } finally {
      setLoading(false);
    }
  };

  return (
    <DashboardLayout title="Customer Dashboard">
      {/* Banner / Call to action */}
      <div style={{
        background: 'linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%)',
        borderRadius: 'var(--radius-lg)',
        padding: '2rem',
        color: 'white',
        marginBottom: '2rem',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'space-between',
        flexWrap: 'wrap',
        gap: '1.5rem',
        boxShadow: '0 10px 25px -5px rgba(79, 70, 229, 0.3)'
      }}>
        <div>
          <h2 style={{ fontSize: '1.5rem', fontWeight: 800, marginBottom: '0.4rem' }}>
            Need help with your account or order?
          </h2>
          <p style={{ opacity: 0.9, fontSize: '0.95rem', maxWidth: '500px' }}>
            Our support agents and AI assistant are ready to help. Submit a ticket and track real-time resolution.
          </p>
        </div>
        <Link
          to="/customer/create-ticket"
          className="btn"
          style={{
            backgroundColor: 'white',
            color: 'var(--primary)',
            fontWeight: 700,
            padding: '0.8rem 1.5rem',
            boxShadow: '0 4px 6px -1px rgba(0, 0, 0, 0.1)'
          }}
        >
          <PlusCircle size={18} />
          <span>+ Create New Ticket</span>
        </Link>
      </div>

      {/* Stats Cards */}
      <div className="stat-grid">
        <StatCard
          title="Total Tickets"
          value={stats.totalTickets}
          icon={Ticket}
          color="var(--primary)"
          bgColor="var(--primary-light)"
        />
        <StatCard
          title="Open Tickets"
          value={stats.openTickets}
          icon={AlertCircle}
          color="var(--info)"
          bgColor="var(--info-light)"
        />
        <StatCard
          title="In Progress"
          value={stats.inProgressTickets}
          icon={Clock}
          color="var(--warning)"
          bgColor="var(--warning-light)"
        />
        <StatCard
          title="Resolved Tickets"
          value={stats.resolvedTickets}
          icon={CheckCircle2}
          color="var(--success)"
          bgColor="var(--success-light)"
        />
      </div>

      {/* Recent Tickets Section */}
      <div className="card">
        <div className="card-header">
          <h3 className="card-title">Recent Tickets</h3>
          <Link to="/customer/tickets" className="btn btn-secondary btn-sm">
            <span>View All Tickets</span>
            <ArrowRight size={14} />
          </Link>
        </div>

        {loading ? (
          <div style={{ textAlign: 'center', padding: '3rem 0', color: 'var(--text-muted)' }}>
            Loading your tickets...
          </div>
        ) : recentTickets.length === 0 ? (
          <div style={{ textAlign: 'center', padding: '3rem 1rem' }}>
            <Ticket size={40} color="var(--text-muted)" style={{ margin: '0 auto 1rem', opacity: 0.5 }} />
            <h4 style={{ fontWeight: 700, marginBottom: '0.35rem' }}>No tickets yet</h4>
            <p style={{ color: 'var(--text-secondary)', fontSize: '0.9rem', marginBottom: '1.25rem' }}>
              You haven't submitted any support requests. If you have an issue, create your first ticket.
            </p>
            <Link to="/customer/create-ticket" className="btn btn-primary btn-sm">
              <PlusCircle size={16} />
              <span>Create First Ticket</span>
            </Link>
          </div>
        ) : (
          <div className="table-container">
            <table className="table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Title</th>
                  <th>Category</th>
                  <th>Priority</th>
                  <th>Status</th>
                  <th>Created Date</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {recentTickets.map((t) => (
                  <tr
                    key={t.id}
                    className="clickable-row"
                    onClick={() => navigate(`/tickets/${t.id}`)}
                  >
                    <td style={{ fontWeight: 600 }}>#{t.id}</td>
                    <td style={{ fontWeight: 600, color: 'var(--text-primary)' }}>{t.title}</td>
                    <td><CategoryBadge category={t.category} /></td>
                    <td><PriorityBadge priority={t.priority} /></td>
                    <td><StatusBadge status={t.status} /></td>
                    <td style={{ fontSize: '0.85rem' }}>
                      {new Date(t.createdAt).toLocaleDateString()}
                    </td>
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
    </DashboardLayout>
  );
};
