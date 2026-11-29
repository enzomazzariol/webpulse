package com.enzomazzariol.webpulse.entities;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
public class Audit {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int score;
    private LocalDateTime fecha;

    @ManyToOne(optional = false)
    @JoinColumn(name = "website_id")
    private Website website;

    protected Audit(){}

    public Audit(Website website, int score){
        this.website = website;
        this.score = score;
        this.fecha = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public int getScore() {
        return score;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public Website getWebsite() {
        return website;
    }

    public void setWebsite(Website website) {
        this.website = website;
    }
}


