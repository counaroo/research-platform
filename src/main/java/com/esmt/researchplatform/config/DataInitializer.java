package com.esmt.researchplatform.config;

import com.esmt.researchplatform.model.*;
import com.esmt.researchplatform.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log =
            LoggerFactory.getLogger(DataInitializer.class);

    private final RoleRepository   roleRepository;
    private final UserRepository   userRepository;
    private final DomainRepository domainRepository;
    private final PasswordEncoder  passwordEncoder;

    public DataInitializer(RoleRepository roleRepository,
                           UserRepository userRepository,
                           DomainRepository domainRepository,
                           PasswordEncoder passwordEncoder) {
        this.roleRepository   = roleRepository;
        this.userRepository   = userRepository;
        this.domainRepository = domainRepository;
        this.passwordEncoder  = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        createRoleIfNotExists("ADMIN");
        createRoleIfNotExists("MANAGER");
        createRoleIfNotExists("USER");

        if (!userRepository.existsByUsername("admin")) {
            Role adminRole = roleRepository.findByName("ADMIN")
                    .orElseThrow();
            User admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .email("admin@esmt.sn")
                    .fullName("Administrateur ESMT")
                    .role(adminRole)
                    .build();
            userRepository.save(admin);
            log.info("Compte créé -> admin / admin123");
        }

        if (!userRepository.existsByUsername("manager")) {
            Role managerRole = roleRepository.findByName("MANAGER")
                    .orElseThrow();
            User manager = User.builder()
                    .username("manager")
                    .password(passwordEncoder.encode("manager123"))
                    .email("manager@esmt.sn")
                    .fullName("Gestionnaire ESMT")
                    .role(managerRole)
                    .build();
            userRepository.save(manager);
            log.info("Compte créé -> manager / manager123");
        }

        if (!userRepository.existsByUsername("candidat")) {
            Role userRole = roleRepository.findByName("USER")
                    .orElseThrow();
            User candidat = User.builder()
                    .username("candidat")
                    .password(passwordEncoder.encode("candidat123"))
                    .email("candidat@esmt.sn")
                    .fullName("Candidat Test")
                    .role(userRole)
                    .build();
            userRepository.save(candidat);
            log.info("Compte créé -> candidat / candidat123");
        }

        createDomainIfNotExists("Intelligence Artificielle");
        createDomainIfNotExists("Santé");
        createDomainIfNotExists("Énergie");
        createDomainIfNotExists("Télécommunications");
        createDomainIfNotExists("Environnement");
        createDomainIfNotExists("Agriculture");
        createDomainIfNotExists("Finance");
        createDomainIfNotExists("Éducation");

        log.info("Données initiales chargées avec succès");
    }

    private void createRoleIfNotExists(String name) {
        if (roleRepository.findByName(name).isEmpty())
            roleRepository.save(Role.builder().name(name).build());
    }

    private void createDomainIfNotExists(String name) {
        if (domainRepository.findByName(name).isEmpty())
            domainRepository.save(
                    Domain.builder().name(name).build());
    }
}