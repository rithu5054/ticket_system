import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { DashboardLayout } from '../../components/layout/DashboardLayout';
import { TicketFilterBar } from '../../components/ticket/TicketFilterBar';
import { StatusBadge, PriorityBadge, CategoryBadge } from '../../components/common/Badges';
import api from '../../api/axios';
import { ChevronLeft, ChevronRight, Sparkles, ChevronRight as ArrowIcon } from 'lucide-react';

export const AgentTicketListPage = () => {
  const [tickets, setTickets] = useState([]);
  const [search, setSearch] = useState('');
  const [status, setStatus] = useState('');
  const [priority, setPriority] = useState('');
  const [category, setCategory] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [totalElements, setTotalElements] = useState(0);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    fetchTickets();
  }, [page, status, priority, category]);

  // Debounced search trigger
  useEffect(() => {
    const timer = setTimeout(() => {
      setPage(0);
      fetchTickets();
    }, 300);
    return () => clearTimeout(timer);
  }, [search]);

  const fetchTickets = async () => {
    try {
      setLoading(true);
      let query = `/tickets?page=${page}&size=10&sortBy=createdAt&direction=desc`;
      if (search.trim()) query += `&search=${encodeURIComponent(search.trim())}`;
      if (status) query += `&status=${status}`;
      if (priority) query += `&priority=${priority}`;
      if (category) query += `&category=${category}`;

      const res = await api.get(query);
      const pageData = res.data.data;
      setTickets(pageData.content);
      setTotalPages(pageData.totalPages);
      setTotalElements(pageData.totalElements);
    } catch (err) {
      console.error('Failed to load tickets queue:', err);
    } finally {
      setLoading(false);
    }
  };

  const handleReset = () => {
    setSearch('');
    setStatus('');
    setPriority('');
    setCategory('');
    setPage(0);
  };

  return (
    <DashboardLayout title="Ticket Queue & Triage">
      {/* Search and Filters Toolbar */}
      <TicketFilterBar
        search={search}
        setSearch={setSearch}
        status={status}
        setStatus={setStatus}
        priority={priority}
        setPriority={setPriority}
        category={category}
        setCategory={setCategory}
        onReset={handleReset}
      />

      <div className="card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
          <div style={{ fontSize: '0.9rem', color: 'var(--text-secondary)' }}>
            Showing <strong>{tickets.length}</strong> of <strong>{totalElements}</strong> tickets
          </div>
        </div>

        {loading ? (
          <div style={{ textAlign: 'center', padding: '3rem 0', color: 'var(--text-muted)' }}>
            Loading queue...
          </div>
        ) : tickets.length === 0 ? (
          <div style={{ textAlign: 'center', padding: '3.5rem 1rem' }}>
            <h4 style={{ fontWeight: 700, marginBottom: '0.35rem' }}>No tickets match your criteria</h4>
            <p style={{ color: 'var(--text-secondary)', fontSize: '0.9rem', marginBottom: '1rem' }}>
              Try adjusting your search keywords or filter values.
            </p>
            <button onClick={handleReset} className="btn btn-secondary btn-sm">
              Clear All Filters
            </button>
          </div>
        ) : (
          <>
            <div className="table-container">
              <table className="table">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Customer</th>
                    <th>Subject</th>
                    <th>Category</th>
                    <th>Priority</th>
                    <th>Status</th>
                    <th>Intelligence</th>
                    <th>Created</th>
                    <th></th>
                  </tr>
                </thead>
                <tbody>
                  {tickets.map((t) => (
                    <tr
                      key={t.id}
                      className="clickable-row"
                      onClick={() => navigate(`/tickets/${t.id}`)}
                    >
                      <td style={{ fontWeight: 700 }}>#{t.id}</td>
                      <td>
                        <div style={{ fontWeight: 600, color: 'var(--text-primary)' }}>{t.customer?.name}</div>
                        <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>{t.customer?.email}</div>
                      </td>
                      <td style={{ fontWeight: 600, maxWidth: '280px' }}>
                        <div style={{ overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                          {t.title}
                        </div>
                      </td>
                      <td><CategoryBadge category={t.category} /></td>
                      <td><PriorityBadge priority={t.priority} /></td>
                      <td><StatusBadge status={t.status} /></td>
                      <td>
                        {t.hasAiAnalysis ? (
                          <span style={{
                            display: 'inline-flex',
                            alignItems: 'center',
                            gap: '0.25rem',
                            fontSize: '0.75rem',
                            color: 'var(--accent-purple)',
                            backgroundColor: 'var(--accent-purple-light)',
                            padding: '0.15rem 0.5rem',
                            borderRadius: 'var(--radius-full)',
                            fontWeight: 700
                          }}>
                            <Sparkles size={12} />
                            Analyzed
                          </span>
                        ) : (
                          <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
                            Pending
                          </span>
                        )}
                      </td>
                      <td style={{ fontSize: '0.85rem' }}>{new Date(t.createdAt).toLocaleDateString()}</td>
                      <td style={{ textAlign: 'right' }}>
                        <ArrowIcon size={16} color="var(--text-muted)" />
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            {/* Pagination Controls */}
            {totalPages > 1 && (
              <div className="pagination">
                <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>
                  Page {page + 1} of {totalPages}
                </div>
                <div className="pagination-controls">
                  <button
                    disabled={page === 0}
                    onClick={() => setPage((p) => Math.max(0, p - 1))}
                    className="btn btn-secondary btn-sm"
                  >
                    <ChevronLeft size={16} />
                    <span>Previous</span>
                  </button>
                  <button
                    disabled={page >= totalPages - 1}
                    onClick={() => setPage((p) => p + 1)}
                    className="btn btn-secondary btn-sm"
                  >
                    <span>Next</span>
                    <ChevronRight size={16} />
                  </button>
                </div>
              </div>
            )}
          </>
        )}
      </div>
    </DashboardLayout>
  );
};
