import React from 'react';

export const StatCard = ({ title, value, icon: Icon, color = 'var(--primary)', bgColor = 'var(--primary-light)' }) => {
  return (
    <div className="stat-card">
      <div className="stat-icon-wrapper" style={{ backgroundColor: bgColor, color: color }}>
        {Icon && <Icon size={24} />}
      </div>
      <div>
        <div className="stat-value">{value ?? 0}</div>
        <div className="stat-label">{title}</div>
      </div>
    </div>
  );
};
