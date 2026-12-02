package com.enzomazzariol.webpulse;

import com.enzomazzariol.webpulse.entities.Website;
import com.enzomazzariol.webpulse.repositories.AuditRepository;
import com.enzomazzariol.webpulse.repositories.WebsiteRepository;
import com.enzomazzariol.webpulse.services.WebsiteService;
import com.enzomazzariol.webpulse.exceptions.DuplicateUrlException;
import com.enzomazzariol.webpulse.exceptions.InvalidNameException;
import com.enzomazzariol.webpulse.exceptions.InvalidUrlException;
import com.enzomazzariol.webpulse.exceptions.NotExistsException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WebsiteServiceTest {

    /*
    * Patron AAA:
    * Arrange -> Act -> Assert
    * */
    @Mock WebsiteRepository repo;
    private WebsiteService websiteService;
    @Mock private AuditRepository auditRepository;

    @BeforeEach
    void setUp(){
        websiteService = new WebsiteService(repo, auditRepository);
    }

    @Test
    void add_urlValida_guardaEnRepositorio() {
        websiteService.add("  HTTPS://EnzoMazzariol.com ", "Enzo Mazzariol");
        ArgumentCaptor<Website> captor = ArgumentCaptor.forClass(Website.class);
        verify(repo).save(captor.capture());

        Website guardado = captor.getValue();
        assertEquals("https://enzomazzariol.com", guardado.getUrl());
        assertEquals("Enzo Mazzariol", guardado.getName());
    }

    @Test
    void add_urlDuplicada_lanzaDuplicateUrlException(){
        when(repo.existsByUrl("https://google.com")).thenReturn(true);
        assertThrows(DuplicateUrlException.class,
                () -> websiteService.add("https://google.com", "Google"));

        verify(repo, never()).save(any());
    }

    @Test
    void add_emptyUrl_lanzaInvalidUrlException(){
        assertThrows(InvalidUrlException.class,
                () -> websiteService.add("", "Google"));
    }

    @Test
    void add_nullUrl_lanzaInvalidUrlException(){
        assertThrows(InvalidUrlException.class,
                () -> websiteService.add(null, "Google"));
    }

    @Test
    void add_nullName_lanzaInvalidNameException(){
        assertThrows(InvalidNameException.class,
                () -> websiteService.add("https://google.com", null));
    }

    @Test
    void add_emptyName_lanzaInvalidNameException(){
        assertThrows(InvalidNameException.class,
                () -> websiteService.add("https://google.com", ""));
    }

    @Test
    void remove_urlInexistente_lanzaNotExistsException(){
        when(repo.findByUrl("https://noexisto.com")).thenReturn(Optional.empty());
        assertThrows(NotExistsException.class,
                () -> websiteService.remove("https://noexisto.com"));

        verify(auditRepository, never()).deleteByWebsite(any());
        verify(repo, never()).delete(any());
    }

    @Test
    void add_urlConDiferenteEsquema_lanzaInvalidUrlException() {
        assertThrows(InvalidUrlException.class,
                () -> websiteService.add("ftp://web.com", "google"));
    }

    @Test
    void find_conUrlInexistente(){
        Optional<Website> website = websiteService.findByUrl("https://x.com");
        assertFalse(website.isPresent());
    }

    @Test
    void remove_borraCorrectamente(){
        Website google = new Website("https://google.com", "google");
        when(repo.findByUrl("https://google.com")).thenReturn(Optional.of(google));

        websiteService.remove("https://google.com");
        verify(auditRepository).deleteByWebsite(google);
        verify(repo).delete(google);
    }

    @Test
    void findByUrl_urlEnMayusculas_laEncuentraNormalizada() {
        when(repo.findByUrl("https://x.com")).thenReturn(Optional.
                of(new Website("https://x.com", "X")));

        Optional<Website> website = websiteService.findByUrl("  HTTPS://X.com ");
        assertTrue(website.isPresent());
    }

    @Test
    void filterByDomain_pasaDominioNormalizado(){
        websiteService.filterByDomain(" GOOGLE   ");
        verify(repo).findByUrlContainingOrderByCreatedAtAsc("google");
    }

    // TDD con Normalizacion de URL
    @Test
    void add_sinEsquema_anadeHttps(){
        websiteService.add("enzomazzariol.com", "Enzo Mazzariol");
        ArgumentCaptor<Website> captor = ArgumentCaptor.forClass(Website.class);
        verify(repo).save(captor.capture());

        Website guardado = captor.getValue();

        assertEquals("https://enzomazzariol.com", guardado.getUrl());
    }

    @Test
    void urlDuplicadaConYSinEsquema(){
        when(repo.existsByUrl("https://enzomazzariol.com")).thenReturn(true);
        assertThrows(DuplicateUrlException.class,
                () -> websiteService.add("enzomazzariol.com", "Enzo"));
    }

    @Test
    void add_urlConBarraAlFinal(){
        websiteService.add("https://google.com/", "google");
        ArgumentCaptor<Website> captor = ArgumentCaptor.forClass(Website.class);
        verify(repo).save(captor.capture());

        Website guardado = captor.getValue();

        assertEquals("https://google.com", guardado.getUrl());
    }

    @Test
    void addUrlConPaginaInterna(){
        websiteService.add("https://web.com/About", "Web");
        ArgumentCaptor<Website> captor = ArgumentCaptor.forClass(Website.class);
        verify(repo).save(captor.capture());

        Website guardado = captor.getValue();

        assertEquals("https://web.com/About", guardado.getUrl());
    }

    @Test
    void addUrlConSoloElEsquema(){
        assertThrows(InvalidUrlException.class,
                () -> websiteService.add("https://", "google"));
    }
}
