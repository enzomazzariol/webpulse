package com.enzomazzariol.webpulse.entities;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
public class Website {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String url;

    @Column(nullable = false)
    private String name;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    protected Website(){}

    public Website(String url, String name){
        this.url = url.toLowerCase();
        this.name = name;
        this.createdAt = LocalDateTime.now();
    }

    public Website(String url, String name, LocalDateTime createdAt){
        this.url = url.toLowerCase();
        this.name = name;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url.toLowerCase();
    }

    public String getName() {
        return name;
    }

    public void setName(String name){
        this.name = name;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Sitio: " +
                "url: " + this.getUrl() + " | name: " + this.getName() + " | created at: " + this.getCreatedAt();
    }

    @Override
    public boolean equals(Object o){
        if(this == o) return true;
        if(o == null || getClass() != o.getClass()) return false;
        Website website = (Website) o;
        return Objects.equals(url, website.url);
    }

    @Override
    public int hashCode(){
        return Objects.hash(url);
    }
}
