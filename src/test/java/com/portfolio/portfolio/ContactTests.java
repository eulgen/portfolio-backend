package com.portfolio.portfolio;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.portfolio.portfolio.contact.BrevoMailer;
import com.portfolio.portfolio.entity.ContactMessage;
import com.portfolio.portfolio.repository.ContactMessageRepository;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
class ContactTests {

    private static final String EMAIL = "visiteur-test@example.com";

    @Autowired
    MockMvc mvc;

    @Autowired
    ContactMessageRepository messages;

    @MockitoBean
    BrevoMailer mailer;

    @AfterEach
    void clean() {
        messages.deleteAll(mine());
    }

    private List<ContactMessage> mine() {
        return messages.findAll().stream().filter(m -> m.getEmail().equals(EMAIL)).toList();
    }

    private ResultActions send(String visitor, String email, String website) throws Exception {
        return mvc.perform(post("/api/contact")
                .header("X-Forwarded-For", visitor)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"fullName":"Visiteur","email":"%s","subject":"Bonjour","message":"Un message","website":"%s"}
                        """.formatted(email, website)));
    }

    @Test
    void sendsAndStoresTheMessageWithoutAuthentication() throws Exception {
        send("10.0.0.1", EMAIL, "").andExpect(status().isNoContent());
        verify(mailer).send(any());
        org.junit.jupiter.api.Assertions.assertTrue(mine().get(0).isSent());
    }

    @Test
    void rejectsInvalidFields() throws Exception {
        send("10.0.0.2", "pas-un-email", "").andExpect(status().isBadRequest());
        verifyNoInteractions(mailer);
    }

    @Test
    void ignoresBotsSilently() throws Exception {
        send("10.0.0.3", EMAIL, "http://spam").andExpect(status().isNoContent());
        verifyNoInteractions(mailer);
        org.junit.jupiter.api.Assertions.assertTrue(mine().isEmpty());
    }

    @Test
    void keepsTheMessageWhenSendingFails() throws Exception {
        doThrow(new IllegalStateException("panne")).when(mailer).send(any());
        send("10.0.0.4", EMAIL, "").andExpect(status().isServiceUnavailable());
        org.junit.jupiter.api.Assertions.assertFalse(mine().get(0).isSent());
    }

    @Test
    void limitsMessagesPerVisitor() throws Exception {
        for (int i = 0; i < 3; i++) {
            send("10.0.0.5", EMAIL, "").andExpect(status().isNoContent());
        }
        send("10.0.0.5", EMAIL, "").andExpect(status().isTooManyRequests());
    }
}
