package com.ticketsystem.entity;

/**
 * User roles for Role-Based Access Control (RBAC).
 * Spring Security uses the 'ROLE_' prefix convention for authorities.
 */
public enum Role {
    ROLE_CUSTOMER,
    ROLE_AGENT,
    ROLE_ADMIN
}
