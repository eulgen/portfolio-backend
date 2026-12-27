package com.portfolio.portfolio.contact;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.portfolio.portfolio.entity.ContactMessage;
import org.junit.jupiter.api.Test;

class ContactEmailTest {

    private static ContactMessage message() {
        ContactMessage message = new ContactMessage();
        message.setFullName("Camille <b>Martin</b>");
        message.setEmail("camille@example.com");
        message.setSubject("Mission \"Java\"");
        message.setMessage("Bonjour,\n<script>alert(1)</script>");
        return message;
    }

    @Test
    void escapesWhatTheVisitorTyped() {
        String html = ContactEmail.html(message(), "");
        assertFalse(html.contains("<script>"));
        assertFalse(html.contains("<b>"));
        assertTrue(html.contains("Bonjour,<br>&lt;script&gt;"));
        assertTrue(html.contains("mailto:camille@example.com?subject=Re%3A%20Mission%20%22Java%22"));
    }

    @Test
    void usesThePatternOnlyFromAPublicHttpsSite() {
        assertTrue(ContactEmail.html(message(), "https://example.com/")
                .contains("https://example.com/email/motif.png"));
        assertFalse(ContactEmail.html(message(), "http://localhost:3000").contains("motif.png"));
    }
}
