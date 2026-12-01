package com.enzomazzariol.webpulse.entities;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class Audit {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int score;

    @Column(name = "audited_at")
    private LocalDateTime auditedAt;

    @ManyToOne(optional = false)
    @JoinColumn(name = "website_id")
    private Website website;

    protected Audit(){}

    public Audit(Website website, int score){
        this.website = website;
        this.score = score;
        this.auditedAt = LocalDateTime.now();
    }

    public Audit(Website website, int score, LocalDateTime auditedAt){
        this.website = website;
        this.score = score;
        this.auditedAt = auditedAt;
    }
    public Long getId() {
        return id;
    }

    public int getScore() {
        return score;
    }

    public LocalDateTime getAuditedAt() {
        return auditedAt;
    }

    public Website getWebsite() {
        return website;
    }

    public void setWebsite(Website website) {
        this.website = website;
    }
}


