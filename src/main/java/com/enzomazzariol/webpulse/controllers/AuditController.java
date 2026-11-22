package com.enzomazzariol.webpulse.controllers;

import com.enzomazzariol.webpulse.dtos.Audit;
import com.enzomazzariol.webpulse.services.AuditService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/audits")
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService){ this.auditService = auditService;}

    @PostMapping
    Audit analyze(@RequestParam String url){
        return auditService.analyzeWebScore(url);
    }

    @GetMapping
    List<Audit> getHistoricByDomain(@RequestParam String url){
        return auditService.getHistoricAudit(url);
    }
}
