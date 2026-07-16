package com.vertexhire.wallet.repository;

import com.vertexhire.wallet.model.User;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory user store. In production this is a Postgres/MySQL table behind Spring
 * Data JPA - swapped in without changing any calling code, since everything else in
 * this service only depends on this repository's method signatures.
 */
@Repository
public class UserRepository {

    private final Map<String, User> byId = new ConcurrentHashMap<>();
    private final Map<String, String> idByEmail = new ConcurrentHashMap<>();

    public User save(User user) {
        byId.put(user.getUserId(), user);
        idByEmail.put(user.getEmail().toLowerCase(), user.getUserId());
        return user;
    }

    public Optional<User> findById(String userId) {
        return Optional.ofNullable(byId.get(userId));
    }

    public Optional<User> findByEmail(String email) {
        return Optional.ofNullable(idByEmail.get(email.toLowerCase())).flatMap(this::findById);
    }

    public boolean existsByEmail(String email) {
        return idByEmail.containsKey(email.toLowerCase());
    }

    public Collection<User> findAll() {
        return byId.values();
    }
}
