package com.portfolio.portfolio.repository;

import com.portfolio.portfolio.entity.ContactMessage;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactMessageRepository extends JpaRepository<ContactMessage, UUID> {

    long countByCreatedAtAfter(Instant since);
}
