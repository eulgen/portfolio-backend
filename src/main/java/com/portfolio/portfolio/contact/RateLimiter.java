package com.portfolio.portfolio.contact;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * Limite les envois par visiteur, en mémoire (remis à zéro au redémarrage).
 * L'adresse annoncée par les relais est falsifiable : le plafond quotidien reste le garde-fou.
 */
@Component
public class RateLimiter {

    static final int MAX = 3;
    static final Duration WINDOW = Duration.ofMinutes(10);

    private final Map<String, Deque<Instant>> hits = new HashMap<>();

    public synchronized boolean tryAcquire(String visitor) {
        Instant limit = Instant.now().minus(WINDOW);
        hits.values().forEach(times -> {
            while (!times.isEmpty() && times.peekFirst().isBefore(limit)) {
                times.pollFirst();
            }
        });
        hits.values().removeIf(Deque::isEmpty);
        Deque<Instant> times = hits.computeIfAbsent(visitor, k -> new ArrayDeque<>());
        if (times.size() >= MAX) {
            return false;
        }
        times.addLast(Instant.now());
        return true;
    }
}
