package com.ufund.api.ufundapi.entity;

// Represents the type of account token. 
// Expires faster compared to the session of a logged in user.
public enum AccountTokenType {
    VERIFY_EMAIL,
    RESET_PASSWORD
}
