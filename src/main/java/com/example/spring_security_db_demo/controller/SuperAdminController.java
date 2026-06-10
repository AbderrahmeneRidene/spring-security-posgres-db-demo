package com.example.spring_security_db_demo.controller;

import com.example.spring_security_db_demo.model.User;
import com.example.spring_security_db_demo.repository.UserRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Controller
@RequestMapping("/superadmin")
@PreAuthorize("hasRole('SUPER_ADMIN')") // Protection renforcée au niveau de la classe
public class SuperAdminController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public SuperAdminController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // 1. Affichage du Dashboard avec la liste des utilisateurs
    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication authentication) {
        model.addAttribute("users", userRepository.findAll());
        if (authentication != null) {
            model.addAttribute("currentUsername", authentication.getName());
        }
        return "superadmin";
    }

    // 2. Création d'un nouvel utilisateur
    @PostMapping("/user/create")
    public String createUser(@RequestParam String username,
                             @RequestParam String password,
                             @RequestParam(required = false) Set<String> roles) {
        
        // Vérifier si l'utilisateur existe déjà
        if (userRepository.findByUsername(username).isPresent()) {
            return "redirect:/superadmin/dashboard?exists";
        }

        User newUser = new User();
        newUser.setUsername(username);
        newUser.setPassword(passwordEncoder.encode(password));
        newUser.setEnabled(true);

        // Assigner les rôles (par défaut USER si rien n'est coché)
        if (roles == null || roles.isEmpty()) {
            newUser.setRoles(Set.of("USER"));
        } else {
            newUser.setRoles(roles);
        }

        userRepository.save(newUser);
        return "redirect:/superadmin/dashboard?created";
    }

    // 3. Activer / Désactiver un utilisateur (Toggle status)
    @PostMapping("/user/toggle/{id}")
    public String toggleUserStatus(@PathVariable Long id, Authentication authentication) {
        Optional<User> userOpt = userRepository.findById(id);

        if (userOpt.isPresent()) {
            User user = userOpt.get();

            // Sécurité : Empêcher le SuperAdmin connecté de se désactiver lui-même
            if (user.getUsername().equals(authentication.getName())) {
                return "redirect:/superadmin/dashboard?selfError";
            }

            user.setEnabled(!user.isEnabled());
            userRepository.save(user);
        }

        return "redirect:/superadmin/dashboard?toggled";
    }

    // 4. Mettre à jour les rôles d'un utilisateur
    @PostMapping("/user/update-roles/{id}")
    public String updateRoles(@PathVariable Long id,
                              @RequestParam(required = false) Set<String> roles,
                              Authentication authentication) {
        Optional<User> userOpt = userRepository.findById(id);

        if (userOpt.isPresent()) {
            User user = userOpt.get();

            // Sécurité : Empêcher le SuperAdmin connecté de retirer son propre rôle SUPER_ADMIN
            if (user.getUsername().equals(authentication.getName()) && (roles == null || !roles.contains("SUPER_ADMIN"))) {
                return "redirect:/superadmin/dashboard?selfError";
            }

            if (roles == null || roles.isEmpty()) {
                user.setRoles(Set.of("USER"));
            } else {
                user.setRoles(roles);
            }

            userRepository.save(user);
        }

        return "redirect:/superadmin/dashboard?rolesUpdated";
    }

    // 5. Supprimer un utilisateur
    @PostMapping("/user/delete/{id}")
    public String deleteUser(@PathVariable Long id, Authentication authentication) {
        Optional<User> userOpt = userRepository.findById(id);

        if (userOpt.isPresent()) {
            User user = userOpt.get();

            // Sécurité : Empêcher le SuperAdmin de s'auto-supprimer
            if (user.getUsername().equals(authentication.getName())) {
                return "redirect:/superadmin/dashboard?selfError";
            }

            userRepository.delete(user);
        }

        return "redirect:/superadmin/dashboard?deleted";
    }

    // 6. Consulter les détails d'un utilisateur sur une nouvelle page
    @GetMapping("/user/details/{id}")
    public String userDetails(@PathVariable Long id, Model model, Authentication authentication) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isPresent()) {
            model.addAttribute("user", userOpt.get());
            if (authentication != null) {
                model.addAttribute("currentUsername", authentication.getName());
            }
            return "userdetails";
        }
        return "redirect:/superadmin/dashboard?notFound";
    }

    // 7. Affichage de la page de création d'un utilisateur
    @GetMapping("/user/create")
    public String createUserForm(Model model, Authentication authentication) {
        if (authentication != null) {
            model.addAttribute("currentUsername", authentication.getName());
        }
        return "createuser";
    }
}
