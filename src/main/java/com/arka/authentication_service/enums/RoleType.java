package com.arka.authentication_service.enums;

/**
 * Enum that defines user roles in the system.
 */
public enum RoleType {
    /** Standard user with limited access */
    USER,

    /** Administrator with elevated privileges */
    ADMIN,

    /** Developer role, with access to development or testing tools */
    DEV,

    /** Super administrator with full system access */
    SUPER_ADMIN
}