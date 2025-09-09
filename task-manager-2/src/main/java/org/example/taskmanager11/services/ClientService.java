package org.example.taskmanager11.services;

import org.example.taskmanager11.model.Client;
import org.example.taskmanager11.repo.ClientRepository;
import org.example.taskmanager11.utils.Utils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Transactional
    public void addClient(String login, String password) {
        if (login == null || login.isBlank())
            throw new RuntimeException("Login cannot be empty");
        if (!isPasswordValid(password))
            throw new RuntimeException("Password must be at least 6 characters and contain letters and digits");

        Client existing = clientRepository.findByLogin(login);
        if (existing != null) {
            throw new RuntimeException("Client already exists: " + login);
        }

        String salt = Utils.generateRandomString(10);
        String hash = Utils.passwordHash(salt, password);
        Client client = new Client(login, salt, hash);
        clientRepository.save(client);
    }

    @Transactional(readOnly = true)
    public boolean checkClient(String login, String password) {
        Client client = clientRepository.findByLogin(login);
        if (client == null) return false;

        String hash = Utils.passwordHash(client.getSalt(), password);
        return hash.equals(client.getPassword());
    }

    @Transactional
    public String changePassword(String login, String oldPassword, String newPassword) {
        Client client = clientRepository.findByLogin(login);
        if (client == null) return "User not found";

        String oldHash = Utils.passwordHash(client.getSalt(), oldPassword);
        if (!oldHash.equals(client.getPassword())) return "Old password is incorrect";

        if (!isPasswordValid(newPassword)) return "New password must be at least 6 characters and contain letters and digits";

        String newSalt = Utils.generateRandomString(10);
        String newHash = Utils.passwordHash(newSalt, newPassword);

        client.setSalt(newSalt);
        client.setPassword(newHash);
        clientRepository.save(client);

        return "SUCCESS";
    }

    @Transactional
    public String resetPassword(String login, String newPassword) {
        Client client = clientRepository.findByLogin(login);
        if (client == null) return "User not found";

        if (!isPasswordValid(newPassword)) return "New password must be at least 6 characters and contain letters and digits";

        String newSalt = Utils.generateRandomString(10);
        String newHash = Utils.passwordHash(newSalt, newPassword);

        client.setSalt(newSalt);
        client.setPassword(newHash);
        clientRepository.save(client);

        return "SUCCESS";
    }

    private boolean isPasswordValid(String password) {
        if (password == null || password.length() < 6) return false;
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) hasLetter = true;
            if (Character.isDigit(c)) hasDigit = true;
        }
        return hasLetter && hasDigit;
    }
}
