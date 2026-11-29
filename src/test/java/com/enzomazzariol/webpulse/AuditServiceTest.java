package com.enzomazzariol.webpulse;

import com.enzomazzariol.webpulse.clients.PageSpeedClient;
import com.enzomazzariol.webpulse.dtos.AuditResponse;
import com.enzomazzariol.webpulse.entities.Website;
import com.enzomazzariol.webpulse.exceptions.NotExistsException;
import com.enzomazzariol.webpulse.repositories.AuditRepository;
import com.enzomazzariol.webpulse.services.AuditService;
import com.enzomazzariol.webpulse.services.WebsiteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AuditServiceTest {

    @Mock AuditRepository repo;
    @Mock PageSpeedClient pageSpeedClient;
    @Mock private WebsiteService websiteService;
    private AuditService auditService;

    @BeforeEach
    void setUp() { auditService = new AuditService(repo, pageSpeedClient, websiteService); }


    @Test
    void getHistoric_webInexistente_lanzaNotExistsException(){
        assertThrows(NotExistsException.class,
                () -> auditService.getHistoricAudit("https://notexists.com"));
    }

    @Test
    void analyze_scoreDecimal_seConvierteAEntero(){
        Website google = new Website("https://google.com", "google");
        when(websiteService.findByUrl("https://google.com")).thenReturn(Optional.of(google));
        when(pageSpeedClient.analyzeWebScore("https://google.com")).thenReturn(0.87);

        AuditResponse response = auditService.analyzeWebScore("https://google.com");

        assertEquals(87, response.score());
        verify(repo).save(any());
    }
}
