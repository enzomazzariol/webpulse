package com.enzomazzariol.webpulse;

import com.enzomazzariol.webpulse.entities.Audit;
import com.enzomazzariol.webpulse.entities.Website;
import com.enzomazzariol.webpulse.repositories.AuditRepository;
import com.enzomazzariol.webpulse.repositories.WebsiteRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@Testcontainers
public class AuditRepositoryTest {

    @Container
    @ServiceConnection

    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired AuditRepository auditRepository;
    @Autowired WebsiteRepository websiteRepository;

    @Test
    void deleteByWebsite_conDosAudits_borraAmbas(){
        Website google = new Website("https://google.com", "google");
        websiteRepository.save(google);

        Audit audit = new Audit(google, 88);
        Audit audit1 = new Audit(google, 95);
        auditRepository.save(audit);
        auditRepository.save(audit1);

        assertEquals(2, auditRepository.deleteByWebsite(google));
        assertEquals(0, auditRepository.count());
    }

    @Test
    void findByWebsiteOrderByAuditedAtDescTest() {
        Website google = new Website("https://google.com", "google");
        Website enzo = new Website("https://enzomazzariol.com", "Enzo");
        websiteRepository.save(google);
        websiteRepository.save(enzo);

        Audit audit = new Audit(google, 88, LocalDateTime.now().minusDays(1));
        Audit audit1 = new Audit(google, 95, LocalDateTime.now());
        Audit audit2 = new Audit(enzo, 84);
        auditRepository.save(audit);
        auditRepository.save(audit1);
        auditRepository.save(audit2);

        List<Audit> audits = auditRepository.findByWebsiteOrderByAuditedAtDesc(google);

        assertEquals(2, audits.size());
        assertEquals(95, audits.getFirst().getScore());

    }

    @Test
    void findByUrlContainingOrderByCreatedAtAscTest(){

    }
}
