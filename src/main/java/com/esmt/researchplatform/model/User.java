package com.esmt.researchplatform.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "users")
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @JsonIgnore
    private String password;

    @Column(unique = true)
    private String email;

    private String fullName;

    private String googleId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "role_id")
    private Role role;

    @JsonIgnore
    @OneToMany(mappedBy = "responsible")
    private List<Project> responsibleProjects;

    @JsonIgnore
    @ManyToMany(mappedBy = "participants")
    private List<Project> participantProjects;

    public User() {}

    // ===== UserDetails =====
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(
                "ROLE_" + (role != null ? role.getName() : "USER")));
    }
    @Override public boolean isAccountNonExpired()     { return true; }
    @Override public boolean isAccountNonLocked()      { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled()               { return true; }

    // ===== Getters & Setters =====
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getGoogleId() { return googleId; }
    public void setGoogleId(String googleId) { this.googleId = googleId; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public List<Project> getResponsibleProjects() { return responsibleProjects; }
    public void setResponsibleProjects(List<Project> p) { this.responsibleProjects = p; }

    public List<Project> getParticipantProjects() { return participantProjects; }
    public void setParticipantProjects(List<Project> p) { this.participantProjects = p; }

    // ===== Builder =====
    public static UserBuilder builder() { return new UserBuilder(); }

    public static class UserBuilder {
        private Long id;
        private String username;
        private String password;
        private String email;
        private String fullName;
        private String googleId;
        private Role role;

        public UserBuilder id(Long id) { this.id = id; return this; }
        public UserBuilder username(String u) { this.username = u; return this; }
        public UserBuilder password(String p) { this.password = p; return this; }
        public UserBuilder email(String e) { this.email = e; return this; }
        public UserBuilder fullName(String f) { this.fullName = f; return this; }
        public UserBuilder googleId(String g) { this.googleId = g; return this; }
        public UserBuilder role(Role r) { this.role = r; return this; }

        public User build() {
            User u = new User();
            u.id = this.id;
            u.username = this.username;
            u.password = this.password;
            u.email = this.email;
            u.fullName = this.fullName;
            u.googleId = this.googleId;
            u.role = this.role;
            return u;
        }
    }
}