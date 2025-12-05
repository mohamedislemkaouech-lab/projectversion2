package org.example;

import java.security.SecureRandom;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simplified Authentication Service
 */
public class AuthService {

    private Map<String, User> users = new ConcurrentHashMap<>();
    private Map<String, Session> sessions = new ConcurrentHashMap<>();
    private SecureRandom random = new SecureRandom();

    public static class User {
        public String email;
        public String name;
        public String id;
        public long created;

        public User(String email, String name) {
            this.email = email;
            this.name = name;
            this.id = "USER_" + UUID.randomUUID().toString().substring(0, 8);
            this.created = System.currentTimeMillis();
        }
    }

    public static class Session {
        public String id;
        public String userId;
        public String token;
        public long expires;
        public String status; // PENDING, CONFIRMED, EXPIRED

        public Session(String id, String userId) {
            this.id = id;
            this.userId = userId;
            this.token = generateToken();
            this.expires = System.currentTimeMillis() + (5 * 60 * 1000); // 5 minutes
            this.status = "PENDING";
        }
    }

    public User registerUser(String email, String name) {
        User user = users.get(email.toLowerCase());
        if (user == null) {
            user = new User(email, name);
            users.put(email.toLowerCase(), user);
            System.out.println("✅ User registered: " + name + " (" + email + ")");
        }
        return user;
    }

    public User getUser(String email) {
        return users.get(email.toLowerCase());
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }

    public String generateSession(String email) {
        User user = getUser(email);
        if (user == null) {
            user = registerUser(email, email.split("@")[0]);
        }

        Session session = new Session(
                "SESS_" + UUID.randomUUID().toString(),
                user.id
        );

        sessions.put(session.id, session);

        // Create login URL
        String url = String.format(
                "http://localhost:8082/confirm?session=%s&token=%s&email=%s",
                session.id,
                session.token,
                java.net.URLEncoder.encode(email, "UTF-8")
        );

        System.out.println("✅ Session created for: " + user.name);
        System.out.println("🌐 Login URL: " + url);

        return url;
    }

    public boolean confirmSession(String sessionId, String token) {
        Session session = sessions.get(sessionId);

        if (session == null) {
            System.out.println("❌ Session not found");
            return false;
        }

        if (!session.token.equals(token)) {
            System.out.println("❌ Invalid token");
            return false;
        }

        if (System.currentTimeMillis() > session.expires) {
            session.status = "EXPIRED";
            System.out.println("❌ Session expired");
            return false;
        }

        session.status = "CONFIRMED";
        System.out.println("✅ Session confirmed: " + sessionId);
        return true;
    }

    private String generateToken() {
        byte[] bytes = new byte[24];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}