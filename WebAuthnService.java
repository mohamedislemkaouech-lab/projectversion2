package passkey;

import modern.PasskeyCredential;

public class WebAuthnService {
    // Référence vers le repository pour accéder aux passkeys
    private final CredentialRepository repository;

    // Constructeur : injection du repository
    public WebAuthnService(CredentialRepository repository) {
        this.repository = repository;
    }
    //  Enregistrer un utilisateur
    public PasskeyCredential registerUser(String username) {
        PasskeyManager manager = new PasskeyManager(repository);
        return manager.createPasskey(username);
    }
    // Authentification
    public boolean authenticate(String id, String username) {
        PasskeyManager manager = new PasskeyManager(repository);
        return manager.validate(id, username); // Vérifie
    }
    // Réinitialiser une passkey
    public PasskeyCredential resetPasskey(String username) {
        PasskeyCredential old = repository.findByUsername(username);
        if (old != null) repository.remove(username);
        return registerUser(username);
    }
    //Supprimer un utilisateur
    public boolean deleteUser(String username) {
        PasskeyCredential cred = repository.findByUsername(username);
        if (cred != null) {
            repository.remove(username);
            return true;
        }
        return false;
    }
}

