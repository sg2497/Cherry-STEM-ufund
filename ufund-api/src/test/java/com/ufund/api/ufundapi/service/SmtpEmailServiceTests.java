package com.ufund.api.ufundapi.service;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;


@Tag("Service")
public class SmtpEmailServiceTests{
    private JavaMailSender mailSender;
    private SmtpEmailService emailService;

    @Test
    public void send_setsFieldsAndSends() {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        SmtpEmailService emailService = new SmtpEmailService(mailSender, "ufund@example.com");
        emailService.send("helper@example.com", "Verify your email", "Click this link");
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());
        SimpleMailMessage message = captor.getValue();
        assertEquals("ufund@example.com", message.getFrom());
        assertArrayEquals(new String[]{"helper@example.com"}, message.getTo());
        assertEquals("Verify your email", message.getSubject());
        assertEquals("Click this link", message.getText());
    }

}