import React, { useState, useEffect } from 'react';
import { DashboardLayout } from '../../components/layout/DashboardLayout';
import api from '../../api/axios';
import { Users, Shield, Check, AlertCircle } from 'lucide-react';

export const UserManagementPage = () => {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [updatingId, setUpdatingId] = useState(null);
  const [feedbackMsg, setFeedbackMsg] = useState('');
  const [errorMsg, setErrorMsg] = useState('');

  useEffect(() => {
    fetchUsers();
  }, []);

  const fetchUsers = async () => {
    try {
      setLoading(true);
      const res = await api.get('/admin/users');
      setUsers(res.data.data);
    } catch (err) {
      setErrorMsg('Failed to load user list.');
    } finally {
      setLoading(false);
    }
  };

  const handleRoleChange = async (userId, newRole) => {
    try {
      setUpdatingId(userId);
      setFeedbackMsg('');
      setErrorMsg('');

      const res = await api.put(`/admin/users/${userId}/role`, { role: newRole });
      const updatedUser = res.data.data;

      setUsers((prev) =>
        prev.map((u) => (u.id === userId ? { ...u, role: updatedUser.role } : u))
      );

      setFeedbackMsg(`Role updated to ${newRole} for ${updatedUser.name}.`);
      setTimeout(() => setFeedbackMsg(''), 4000);
    } catch (err) {
      setErrorMsg(err.response?.data?.message || 'Failed to update user role.');
    } finally {
      setUpdatingId(null);
    }
  };

  return (
    <DashboardLayout title="User & Role Administration">
      <div style={{ marginBottom: '1.5rem' }}>
        <h2 style={{ fontSize: '1.25rem', fontWeight: 800 }}>Platform Users</h2>
        <p style={{ color: 'var(--text-secondary)', fontSize: '0.875rem' }}>
          Inspect user accounts and assign roles (Customer, Support Agent, Administrator).
        </p>
      </div>

      {feedbackMsg && (
        <div style={{
          backgroundColor: 'var(--success-light)',
          color: '#065f46',
          border: '1px solid var(--success-border)',
          padding: '0.75rem 1rem',
          borderRadius: 'var(--radius-md)',
          marginBottom: '1.25rem',
          fontSize: '0.875rem',
          display: 'flex',
          alignItems: 'center',
          gap: '0.5rem'
        }}>
          <Check size={16} />
          <span>{feedbackMsg}</span>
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
          fontSize: '0.875rem',
          display: 'flex',
          alignItems: 'center',
          gap: '0.5rem'
        }}>
          <AlertCircle size={16} />
          <span>{errorMsg}</span>
        </div>
      )}

      <div className="card">
        {loading ? (
          <div style={{ textAlign: 'center', padding: '3rem 0', color: 'var(--text-muted)' }}>
            Loading users...
          </div>
        ) : (
          <div className="table-container">
            <table className="table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Name</th>
                  <th>Email</th>
                  <th>Current Role</th>
                  <th>Modify Role</th>
                  <th>Joined Date</th>
                </tr>
              </thead>
              <tbody>
                {users.map((u) => (
                  <tr key={u.id}>
                    <td style={{ fontWeight: 700 }}>#{u.id}</td>
                    <td style={{ fontWeight: 600, color: 'var(--text-primary)' }}>{u.name}</td>
                    <td>{u.email}</td>
                    <td>
                      <span className="user-role-badge" style={{
                        backgroundColor: u.role === 'ROLE_ADMIN' ? '#ecfdf5' : u.role === 'ROLE_AGENT' ? '#f5f3ff' : 'var(--bg-subtle)',
                        color: u.role === 'ROLE_ADMIN' ? '#047857' : u.role === 'ROLE_AGENT' ? 'var(--accent-purple)' : 'var(--text-secondary)'
                      }}>
                        {u.role.replace('ROLE_', '')}
                      </span>
                    </td>
                    <td>
                      <select
                        className="filter-select"
                        disabled={updatingId === u.id}
                        value={u.role}
                        onChange={(e) => handleRoleChange(u.id, e.target.value)}
                        style={{ fontSize: '0.8rem', padding: '0.35rem 0.65rem' }}
                      >
                        <option value="ROLE_CUSTOMER">CUSTOMER</option>
                        <option value="ROLE_AGENT">AGENT</option>
                        <option value="ROLE_ADMIN">ADMIN</option>
                      </select>
                    </td>
                    <td style={{ fontSize: '0.85rem' }}>
                      {new Date(u.createdAt).toLocaleDateString()}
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
