package com.enzomazzariol.webpulse.repositories;

import com.enzomazzariol.webpulse.entities.Audit;
import com.enzomazzariol.webpulse.entities.Website;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditRepository extends JpaRepository<Audit, Long> {

    List<Audit> findByWebsiteOrderByFechaDesc(Website website);

    Boolean deleteByWebsite(Website website);
}
