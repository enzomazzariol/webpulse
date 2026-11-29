package com.enzomazzariol.webpulse.repositories;

import com.enzomazzariol.webpulse.entities.Website;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WebsiteRepository extends JpaRepository<Website, Long> {

    boolean existsByUrl(String url);

    Optional<Website> findByUrl(String url);

    List<Website> findByUrlContainingOrderByFechaAltaAsc(String domain);
}
