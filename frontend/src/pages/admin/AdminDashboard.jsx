import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { DashboardLayout } from '../../components/layout/DashboardLayout';
import { StatCard } from '../../components/common/StatCard';
import api from '../../api/axios';
import {
  Users,
  UserCheck,
  Headphones,
  Shield,
  Ticket,
  AlertCircle,
  Clock,
  CheckCircle2,
  ArrowRight,
  Flame
} from 'lucide-react';

export const AdminDashboard = () => {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchAdminStats();
  }, []);

  const fetchAdminStats = async () => {
    try {
      setLoading(true);
      const res = await api.get('/admin/statistics');
      setStats(res.data.data);
    } catch (err) {
      console.error('Failed to load admin stats:', err);
    } finally {
      setLoading(false);
    }
  };

  return (
    <DashboardLayout title="System Administration & Analytics">
      {/* Header bar */}
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem' }}>
        <div>
          <h2 style={{ fontSize: '1.25rem', fontWeight: 800 }}>Platform Intelligence Metrics</h2>
          <p style={{ color: 'var(--text-secondary)', fontSize: '0.875rem' }}>
            Real-time aggregate data across users, support ticket loads, and resolution rates.
          </p>
        </div>
        <Link to="/admin/users" className="btn btn-secondary btn-sm">
          <Users size={16} />
          <span>Manage User Roles</span>
        </Link>
      </div>

      {loading || !stats ? (
        <div style={{ textAlign: 'center', padding: '4rem 0', color: 'var(--text-muted)' }}>
          Loading system metrics...
        </div>
      ) : (
        <>
          {/* User Metrics Grid */}
          <div style={{ marginBottom: '2rem' }}>
            <h3 style={{ fontSize: '1rem', fontWeight: 700, marginBottom: '1rem', color: 'var(--text-secondary)' }}>
              User Demographics
            </h3>
            <div className="stat-grid">
              <StatCard
                title="Total Registered Users"
                value={stats.totalUsers}
                icon={Users}
                color="var(--primary)"
                bgColor="var(--primary-light)"
              />
              <StatCard
                title="Customers"
                value={stats.totalCustomers}
                icon={UserCheck}
                color="var(--secondary)"
                bgColor="var(--secondary-light)"
              />
              <StatCard
                title="Support Agents"
                value={stats.totalAgents}
                icon={Headphones}
                color="var(--accent-purple)"
                bgColor="var(--accent-purple-light)"
              />
              <StatCard
                title="Administrators"
                value={stats.totalAdmins}
                icon={Shield}
                color="#047857"
                bgColor="#ecfdf5"
              />
            </div>
          </div>

          {/* Ticket Lifecycle Metrics Grid */}
          <div>
            <h3 style={{ fontSize: '1rem', fontWeight: 700, marginBottom: '1rem', color: 'var(--text-secondary)' }}>
              Support Operations & Throughput
            </h3>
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
              <StatCard
                title="Urgent Priority Tickets"
                value={stats.urgentTickets}
                icon={Flame}
                color="var(--danger)"
                bgColor="var(--danger-light)"
              />
            </div>
          </div>
        </>
      )}
    </DashboardLayout>
  );
};
