package passkey;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;

public class QRSessionManager {
    // Durée de validité d'une session QR : 5 minutes
    private static final long EXPIRATION_MS = 5 * 60 * 1000;
    // Map thread-safe pour stocker sessions QR : ID → QRSession
    private static final Map<String, QRSession> sessions = new ConcurrentHashMap<>();
    // nettoyage automatique des sessions expirées
    static {
        // Création d'un scheduler pour exécuter périodiquement une tâche
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

        // Tâche qui supprime toutes les sessions expirées toutes les minutes
        scheduler.scheduleAtFixedRate(() -> {
            sessions.entrySet().removeIf(e -> e.getValue().isExpired());
        }, 0, 1, TimeUnit.MINUTES);
    }
    // Classe interne représentant une session QR
    public static class QRSession {
        public String username;  // Nom de l'utilisateur
        public long createdAt;   // Timestamp de création

        public QRSession(String username) {
            this.username = username;
            this.createdAt = System.currentTimeMillis(); // Heure de création
        }

        // Vérifie si la session a dépassé sa durée de validité
        public boolean isExpired() {
            return System.currentTimeMillis() - createdAt > EXPIRATION_MS;
        }
    }
    // Crée une novel session QR pour un ut
    public static String createSession(String username) {
        String id = UUID.randomUUID().toString();
        sessions.put(id, new QRSession(username));
        System.out.println("Created QR session " + id + " for " + username);
        return id;}
    // Récupère une session QR via son ID
    public static QRSession getSession(String id) {
        QRSession session = sessions.get(id);
        if (session == null || session.isExpired()) { // Si expirée ou no
            sessions.remove(id);
            return null;}
        return session;}
    // Supprime mnuelle une session QR
    public static void removeSession(String id) {
        sessions.remove(id);
    }
}
