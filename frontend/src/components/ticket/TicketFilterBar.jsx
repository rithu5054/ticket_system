import React from 'react';
import { Search, X } from 'lucide-react';

export const TicketFilterBar = ({
  search,
  setSearch,
  status,
  setStatus,
  priority,
  setPriority,
  category,
  setCategory,
  onReset
}) => {
  return (
    <div className="toolbar">
      {/* Search Input */}
      <div className="search-box">
        <Search size={16} color="var(--text-muted)" />
        <input
          type="text"
          placeholder="Search tickets by title or issue..."
          value={search}
          onChange={(e) => setSearch(e.target.value)}
        />
        {search && (
          <button
            onClick={() => setSearch('')}
            style={{ background: 'none', border: 'none', cursor: 'pointer', display: 'flex' }}
          >
            <X size={14} color="var(--text-muted)" />
          </button>
        )}
      </div>

      {/* Filter Dropdowns */}
      <div className="filter-group">
        <select
          className="filter-select"
          value={status}
          onChange={(e) => setStatus(e.target.value)}
        >
          <option value="">All Statuses</option>
          <option value="OPEN">Open</option>
          <option value="IN_PROGRESS">In Progress</option>
          <option value="RESOLVED">Resolved</option>
          <option value="CLOSED">Closed</option>
        </select>

        <select
          className="filter-select"
          value={priority}
          onChange={(e) => setPriority(e.target.value)}
        >
          <option value="">All Priorities</option>
          <option value="LOW">Low</option>
          <option value="MEDIUM">Medium</option>
          <option value="HIGH">High</option>
          <option value="URGENT">Urgent</option>
        </select>

        <select
          className="filter-select"
          value={category}
          onChange={(e) => setCategory(e.target.value)}
        >
          <option value="">All Categories</option>
          <option value="TECHNICAL">Technical</option>
          <option value="BILLING">Billing</option>
          <option value="ACCOUNT">Account</option>
          <option value="GENERAL">General</option>
          <option value="FEATURE_REQUEST">Feature Request</option>
        </select>

        {(search || status || priority || category) && (
          <button onClick={onReset} className="btn btn-secondary btn-sm">
            Reset Filters
          </button>
        )}
      </div>
    </div>
  );
};
