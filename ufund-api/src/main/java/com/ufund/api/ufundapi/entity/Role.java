package com.ufund.api.ufundapi.entity;

/**
 * The available roles are MANAGER and HELPER.
 * MANAGER: A user who can add, edit, and remove needs from the cupboard.
 * HELPER: A user who can only browse needs in the cupboard and add them to the funding basket.
 * Role
 */
public enum Role {
    MANAGER,
    HELPER
}
