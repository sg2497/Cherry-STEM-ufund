package com.ufund.api.ufundapi.service;

/**
 * Will send emails to users with the specified subject and body.
 */
public interface EmailService {
    void send(String to, String subject, String body);
}
