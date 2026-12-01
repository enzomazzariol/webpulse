package com.enzomazzariol.webpulse.services;

import com.enzomazzariol.webpulse.dtos.AuditResponse;
import com.enzomazzariol.webpulse.entities.Website;
import com.enzomazzariol.webpulse.entities.Audit;
import com.enzomazzariol.webpulse.exceptions.NotExistsException;
import com.enzomazzariol.webpulse.clients.PageSpeedClient;
import com.enzomazzariol.webpulse.repositories.AuditRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AuditService {

    private final WebsiteService websiteService;
    private final PageSpeedClient pageSpeedClient;
    private final AuditRepository auditRepository;
    private static final Logger log = LoggerFactory.getLogger(AuditService.class);

    public AuditService(AuditRepository auditRepository, PageSpeedClient pageSpeedClient, WebsiteService websiteService){
        this.auditRepository = auditRepository;
        this.websiteService = websiteService;
        this.pageSpeedClient = pageSpeedClient;
    }

    public AuditResponse analyzeWebScore(String url){
       Website website = websiteService.findByUrl(url)
                .orElseThrow(() -> new NotExistsException("Este website no existe"));

        log.info("Analizando webscore {}", website.getUrl());
        double score = pageSpeedClient.analyzeWebScore(website.getUrl());
        int scoreNumber = Math.toIntExact(Math.round(score * 100));

        Audit audit = new Audit(website, scoreNumber);
        auditRepository.save(audit);

        return new AuditResponse(website.getUrl(), scoreNumber, audit.getAuditedAt());
    }

    public List<AuditResponse> getHistoricAudit(String url){
        Website website = websiteService.findByUrl(url)
                .orElseThrow(() -> new NotExistsException("Este website no existe"));

        log.info("Obteniendo el historico de análisis de {}", website.getUrl());
        List<Audit> audits = auditRepository.findByWebsiteOrderByAuditedAtDesc(website);
        return audits.stream().map(AuditResponse::from).toList();
    }
}
