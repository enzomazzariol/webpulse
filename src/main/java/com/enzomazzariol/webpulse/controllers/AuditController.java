package com.enzomazzariol.webpulse.controllers;

import com.enzomazzariol.webpulse.dtos.AuditResponse;
import com.enzomazzariol.webpulse.entities.Audit;
import com.enzomazzariol.webpulse.services.AuditService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/audits")
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService){ this.auditService = auditService;}

    @PostMapping
    AuditResponse analyze(@RequestParam String url){
        return auditService.analyzeWebScore(url);
    }

    @GetMapping
    List<AuditResponse> getHistoricByDomain(@RequestParam String url){
        return auditService.getHistoricAudit(url);
    }
}
