import React from 'react';
import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';

/**
 * Route wrapper that enforces authentication and role-based permissions.
 */
const ProtectedRoute = ({ children, allowedRoles }) => {
  const { user, token, logout } = useAuth();
  const location = useLocation();

  if (!token || !user) {
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  if (allowedRoles && !allowedRoles.includes(user.role)) {
    // Prevent infinite loop: if they are trying to access a customer route but don't have the exact role
    if (user.role === 'ROLE_AGENT' && location.pathname !== '/agent/dashboard') {
      return <Navigate to="/agent/dashboard" replace />;
    } 
    if (user.role === 'ROLE_ADMIN' && location.pathname !== '/admin/dashboard') {
      return <Navigate to="/admin/dashboard" replace />;
    } 
    
    // If we reach here, the role is either unrecognized or they are stuck.
    // Display an error directly on screen to break the blank-screen loop.
    return (
      <div style={{ padding: '3rem', textAlign: 'center', fontFamily: 'sans-serif' }}>
        <h2>Unauthorized Access</h2>
        <p>Your account role ({user.role || 'Unknown'}) does not have permission to view this page.</p>
        <button 
          onClick={() => logout()} 
          style={{ padding: '0.5rem 1rem', marginTop: '1rem', cursor: 'pointer' }}
        >
          Logout and Try Again
        </button>
      </div>
    );
  }

  return children;
};

export default ProtectedRoute;
