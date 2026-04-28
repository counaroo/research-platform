package com.esmt.researchplatform.model;

import jakarta.persistence.*;

@Entity
@Table(name = "domains")
public class Domain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;

    public Domain() {}

    public Domain(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public static DomainBuilder builder() { return new DomainBuilder(); }

    public static class DomainBuilder {
        private Long id;
        private String name;
        public DomainBuilder id(Long id) { this.id = id; return this; }
        public DomainBuilder name(String name) { this.name = name; return this; }
        public Domain build() { return new Domain(id, name); }
    }
}