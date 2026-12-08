import React from 'react';
import { NavLink } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import {
  LayoutDashboard,
  PlusCircle,
  Ticket,
  Users,
  LogOut,
  Sparkles,
  LifeBuoy
} from 'lucide-react';

export const Sidebar = () => {
  const { user, logout, isCustomer, isAgent, isAdmin } = useAuth();

  const getRoleLabel = () => {
    if (isCustomer) return 'Customer';
    if (isAgent) return 'Support Agent';
    if (isAdmin) return 'Administrator';
    return 'User';
  };

  return (
    <aside className="sidebar">
      {/* Sidebar Header / Brand */}
      <div className="sidebar-header">
        <div className="logo-badge">
          <Sparkles size={20} />
        </div>
        <div className="logo-text">
          Ticket<span style={{ color: 'var(--primary)' }}>AI</span>
        </div>
      </div>

      {/* Navigation Links */}
      <nav className="sidebar-nav">
        {isCustomer && (
          <>
            <div className="nav-section-title">Support Portal</div>
            <NavLink to="/customer/dashboard" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
              <LayoutDashboard size={18} />
              <span>Dashboard</span>
            </NavLink>
            <NavLink to="/customer/create-ticket" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
              <PlusCircle size={18} />
              <span>Create Ticket</span>
            </NavLink>
            <NavLink to="/customer/tickets" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
              <Ticket size={18} />
              <span>My Tickets</span>
            </NavLink>
          </>
        )}

        {(isAgent || isAdmin) && (
          <>
            <div className="nav-section-title">Helpdesk Operations</div>
            <NavLink to="/agent/dashboard" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
              <LayoutDashboard size={18} />
              <span>Agent Dashboard</span>
            </NavLink>
            <NavLink to="/agent/tickets" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
              <Ticket size={18} />
              <span>Ticket Queue</span>
            </NavLink>
          </>
        )}

        {isAdmin && (
          <>
            <div className="nav-section-title">Administration</div>
            <NavLink to="/admin/dashboard" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
              <LifeBuoy size={18} />
              <span>Admin Metrics</span>
            </NavLink>
            <NavLink to="/admin/users" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
              <Users size={18} />
              <span>User Management</span>
            </NavLink>
          </>
        )}
      </nav>

      {/* Footer / User Profile & Logout */}
      <div className="sidebar-footer">
        <div className="user-snippet">
          <div className="user-avatar">
            {user?.name ? user.name.charAt(0).toUpperCase() : 'U'}
          </div>
          <div className="user-info">
            <div className="user-name">{user?.name}</div>
            <span className="user-role-badge">{getRoleLabel()}</span>
          </div>
          <button
            onClick={logout}
            className="btn btn-secondary btn-sm"
            title="Log out"
            style={{ padding: '0.4rem', border: 'none' }}
          >
            <LogOut size={16} color="var(--text-muted)" />
          </button>
        </div>
      </div>
    </aside>
  );
};
