package com.enzomazzariol.webpulse;

import com.enzomazzariol.webpulse.services.WebsiteService;
import com.enzomazzariol.webpulse.exceptions.DuplicateUrlException;
import com.enzomazzariol.webpulse.exceptions.InvalidNameException;
import com.enzomazzariol.webpulse.exceptions.InvalidUrlException;
import com.enzomazzariol.webpulse.exceptions.NotExistsException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class WebsiteServiceTest {

    /*
    * Patron AAA:
    * Arrange -> Act -> Assert
    * */
    private WebsiteService websiteService;

    @BeforeEach
    void setUp(){
        websiteService = new WebsiteService();
    }

    @Test
    void add_urlValida_aparece_en_findAll() {
        // Arrange ya esta en el setup
        // Act:
        websiteService.add("https://enzomazzariol.com", "Enzo Mazzariol");
        List<Website> websites = websiteService.findAll();
        int total = websites.size();

        // Assert (Comprobar)
        assertEquals(1, total);
    }

    @Test
    void add_urlDuplicada_lanzaDuplicateUrlException(){
        websiteService.add("https://google.com", "Google");
        assertThrows(DuplicateUrlException.class,
                () -> websiteService.add("https://google.com", "Google"));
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
    void add_nullNombre_lanzaInvalidNameException(){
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
        assertThrows(NotExistsException.class,
                () -> websiteService.remove("https://noexisto.com"));
    }

    @Test
    void add_urlSinHTTPS_lanzaInvalidUrlException() {
        assertThrows(InvalidUrlException.class,
                () -> websiteService.add("google.com", "google"));
    }

    @Test
    void find_conUrlInexistente(){
        websiteService.add("https://google.com", "Google");
        Optional<Website> website = websiteService.findByUrl("https://noexiste.com");
        boolean existe = website.isPresent();
        assertFalse(existe);
    }

    @Test
    void remove_borraCorrectamente(){
        websiteService.add("https://google.com", "google");
        websiteService.remove("https://google.com");
        Optional<Website> websiteRemoved = websiteService.findByUrl("https://google.com");
        boolean existe = websiteRemoved.isPresent();
        assertFalse(existe);
    }

    @Test
    void findByUrl_urlEnMayusculas_laEncuentraNormalizada() {
        websiteService.add("HTTPS://X.com", "Twitter");

        Optional<Website> newWebsite = websiteService.findByUrl("https://x.com");
        boolean existe = newWebsite.isPresent();

        assertTrue(existe);
    }

    @Test
    void filterByDomain_filtraYOrdenaPorFecha(){
        websiteService.add("https://google.com", "Google");
        websiteService.add("https://enzomazzariol.com", "Enzo Mazzariol");
        websiteService.add("https://x.com", "X");
        websiteService.add("https://google-dos.com", "Google 2");

        List<Website> websites = websiteService.findAll();
        websites.getFirst().setFechaAlta(LocalDate.of(2004, 1, 23));
        websites.get(1).setFechaAlta(LocalDate.of(2020, 8, 25));
        websites.get(2).setFechaAlta(LocalDate.of(2008, 7, 28));
        websites.get(3).setFechaAlta(LocalDate.of(1998, 7, 8));

        List<Website> filtered = websiteService.filterByDomain("google");
        assertEquals(2, filtered.size());
        assertEquals("https://google-dos.com", filtered.get(0).getUrl());
        assertEquals("https://google.com", filtered.get(1).getUrl());
    }
}
