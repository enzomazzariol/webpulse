package com.enzomazzariol.webpulse.dtos;

import com.enzomazzariol.webpulse.entities.Audit;

import java.time.LocalDateTime;

public record AuditResponse(String url, int score, LocalDateTime auditedAt) {

    public static AuditResponse from(Audit audit){
        return new AuditResponse(
                audit.getWebsite().getUrl(),
                audit.getScore(),
                audit.getAuditedAt()
        );
    }
}
