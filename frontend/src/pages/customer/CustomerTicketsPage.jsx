import React, { useState, useEffect } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { DashboardLayout } from '../../components/layout/DashboardLayout';
import { StatusBadge, PriorityBadge, CategoryBadge } from '../../components/common/Badges';
import api from '../../api/axios';
import { PlusCircle, ChevronLeft, ChevronRight, Ticket } from 'lucide-react';

export const CustomerTicketsPage = () => {
  const [tickets, setTickets] = useState([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [totalElements, setTotalElements] = useState(0);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    fetchTickets();
  }, [page]);

  const fetchTickets = async () => {
    try {
      setLoading(true);
      const res = await api.get(`/tickets?page=${page}&size=10&sortBy=createdAt&direction=desc`);
      const pageData = res.data.data;
      setTickets(pageData.content);
      setTotalPages(pageData.totalPages);
      setTotalElements(pageData.totalElements);
    } catch (err) {
      console.error('Failed to load tickets:', err);
    } finally {
      setLoading(false);
    }
  };

  return (
    <DashboardLayout title="My Support Tickets">
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem' }}>
        <div>
          <h2 style={{ fontSize: '1.25rem', fontWeight: 800 }}>All Submitted Requests</h2>
          <p style={{ color: 'var(--text-secondary)', fontSize: '0.875rem' }}>
            Showing {totalElements} total support ticket{totalElements !== 1 ? 's' : ''}
          </p>
        </div>
        <Link to="/customer/create-ticket" className="btn btn-primary">
          <PlusCircle size={16} />
          <span>New Ticket</span>
        </Link>
      </div>

      <div className="card">
        {loading ? (
          <div style={{ textAlign: 'center', padding: '3rem 0', color: 'var(--text-muted)' }}>
            Loading your tickets...
          </div>
        ) : tickets.length === 0 ? (
          <div style={{ textAlign: 'center', padding: '3.5rem 1rem' }}>
            <Ticket size={48} color="var(--text-muted)" style={{ margin: '0 auto 1rem', opacity: 0.4 }} />
            <h4 style={{ fontWeight: 700, marginBottom: '0.35rem' }}>No tickets found</h4>
            <p style={{ color: 'var(--text-secondary)', fontSize: '0.9rem', marginBottom: '1.25rem' }}>
              You haven't submitted any tickets yet.
            </p>
            <Link to="/customer/create-ticket" className="btn btn-primary btn-sm">
              <PlusCircle size={16} />
              <span>Create Ticket</span>
            </Link>
          </div>
        ) : (
          <>
            <div className="table-container">
              <table className="table">
                <thead>
                  <tr>
                    <th>Ticket ID</th>
                    <th>Subject</th>
                    <th>Category</th>
                    <th>Priority</th>
                    <th>Status</th>
                    <th>Created Date</th>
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
                      <td style={{ fontWeight: 600, color: 'var(--text-primary)' }}>{t.title}</td>
                      <td><CategoryBadge category={t.category} /></td>
                      <td><PriorityBadge priority={t.priority} /></td>
                      <td><StatusBadge status={t.status} /></td>
                      <td style={{ fontSize: '0.85rem' }}>{new Date(t.createdAt).toLocaleDateString()}</td>
                      <td style={{ textAlign: 'right' }}>
                        <ChevronRight size={16} color="var(--text-muted)" />
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            {/* Pagination */}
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
