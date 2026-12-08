import React from 'react';

export const StatusBadge = ({ status }) => {
  const normalized = (status || 'OPEN').toLowerCase();
  const label = status ? status.replace('_', ' ') : 'OPEN';

  return (
    <span className={`badge badge-status-${normalized}`}>
      ● {label}
    </span>
  );
};

export const PriorityBadge = ({ priority }) => {
  const normalized = (priority || 'MEDIUM').toLowerCase();
  return (
    <span className={`badge badge-priority-${normalized}`}>
      {priority || 'MEDIUM'}
    </span>
  );
};

export const SentimentBadge = ({ sentiment }) => {
  const normalized = (sentiment || 'NEUTRAL').toLowerCase();
  let emoji = '😐';
  if (normalized === 'positive') emoji = '😊';
  if (normalized === 'negative') emoji = '😟';

  return (
    <span className={`badge badge-sentiment-${normalized}`}>
      {emoji} {sentiment || 'NEUTRAL'}
    </span>
  );
};

export const CategoryBadge = ({ category }) => {
  return (
    <span style={{
      fontSize: '0.75rem',
      fontWeight: '600',
      color: 'var(--text-secondary)',
      backgroundColor: 'var(--bg-subtle)',
      padding: '0.2rem 0.55rem',
      borderRadius: 'var(--radius-sm)',
      border: '1px solid var(--border-color)',
      textTransform: 'uppercase'
    }}>
      {category ? category.replace('_', ' ') : 'GENERAL'}
    </span>
  );
};
