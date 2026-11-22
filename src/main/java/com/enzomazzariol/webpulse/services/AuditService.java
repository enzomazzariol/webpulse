package com.enzomazzariol.webpulse.services;

import com.enzomazzariol.webpulse.Website;
import com.enzomazzariol.webpulse.dtos.Audit;
import com.enzomazzariol.webpulse.exceptions.NotExistsException;
import com.enzomazzariol.webpulse.clients.PageSpeedClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class AuditService {

    private final WebsiteService websiteService;
    private final PageSpeedClient pageSpeedClient;
    private final Map<String, List<Audit>> audits = new LinkedHashMap<>();
    private static final Logger log = LoggerFactory.getLogger(AuditService.class);

    public AuditService(PageSpeedClient pageSpeedClient, WebsiteService websiteService){
        this.websiteService = websiteService;
        this.pageSpeedClient = pageSpeedClient;
    }

    public Audit analyzeWebScore(String url){
       Website website = websiteService.findByUrl(url)
                .orElseThrow(() -> new NotExistsException("Este website no existe"));

        log.info("Analizando webscore {}", website.getUrl());
        double score = pageSpeedClient.analyzeWebScore(website.getUrl());
        int scoreNumber = Math.toIntExact(Math.round(score * 100));

        Audit audit = new Audit(website.getUrl(), scoreNumber, LocalDateTime.now());
        audits.computeIfAbsent(website.getUrl(), k -> new ArrayList<>()).add(audit);

        return audit;
    }

    public List<Audit> getHistoricAudit(String url){
        Website website = websiteService.findByUrl(url)
                .orElseThrow(() -> new NotExistsException("Este website no existe"));

        log.info("Obteniendo el historico de análisis de {}", website.getUrl());
        return List.copyOf(audits.getOrDefault(website.getUrl(), List.of()));
    }
}
