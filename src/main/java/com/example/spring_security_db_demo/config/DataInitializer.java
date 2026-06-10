package com.example.spring_security_db_demo.config;

import com.example.spring_security_db_demo.model.User;
import com.example.spring_security_db_demo.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        // Insérer des données initiales si la base de données est vide
        if (userRepository.count() == 0) {
            System.out.println("---- BASE DE DONNÉES VIDE : Insertion des utilisateurs de test ----");

            // 1. Créer l'utilisateur standard (rôle USER)
            User user = new User();
            user.setUsername("user");
            // Le mot de passe stocké en BDD est hashé
            user.setPassword(passwordEncoder.encode("password"));
            user.setEnabled(true);
            user.setRoles(Set.of("USER"));
            userRepository.save(user);

            // 2. Créer l'administrateur (rôles USER et ADMIN)
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setEnabled(true);
            admin.setRoles(Set.of("USER", "ADMIN"));
            userRepository.save(admin);

            // 3. Créer le super-administrateur (rôles USER, ADMIN, SUPER_ADMIN)
            User superAdmin = new User();
            superAdmin.setUsername("superadmin");
            superAdmin.setPassword(passwordEncoder.encode("super123"));
            superAdmin.setEnabled(true);
            superAdmin.setRoles(Set.of("USER", "ADMIN", "SUPER_ADMIN"));
            userRepository.save(superAdmin);

            System.out.println("--> Utilisateurs 'user', 'admin' et 'superadmin' créés avec succès dans la base de données !");
        } else {
            System.out.println("---- BASE DE DONNÉES DÉJÀ INITIALISÉE ----");
        }
    }
}
