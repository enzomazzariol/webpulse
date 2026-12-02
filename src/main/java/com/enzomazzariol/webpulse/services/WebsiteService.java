package com.enzomazzariol.webpulse.services;

import com.enzomazzariol.webpulse.entities.Website;
import com.enzomazzariol.webpulse.exceptions.DuplicateUrlException;
import com.enzomazzariol.webpulse.exceptions.InvalidNameException;
import com.enzomazzariol.webpulse.exceptions.InvalidUrlException;
import com.enzomazzariol.webpulse.exceptions.NotExistsException;
import com.enzomazzariol.webpulse.repositories.AuditRepository;
import com.enzomazzariol.webpulse.repositories.WebsiteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;

@Service
public class WebsiteService {
    private final WebsiteRepository websiteRepository;
    private final AuditRepository auditRepository;

    public WebsiteService(WebsiteRepository websiteRepository, AuditRepository auditRepository){
        this.websiteRepository = websiteRepository;
        this.auditRepository = auditRepository;
    }

    public void add(String url, String name){

        if(url == null){
            throw new InvalidUrlException("la url es obligatoria");
        } else if (name == null) {
            throw new InvalidNameException("El nombre es obligatorio");
        }

        url = normalizeUrl(url);

        name = name.trim();
        if( name.isBlank()){
            throw new InvalidNameException("El nombre esta vacio");
        }

        if (websiteRepository.existsByUrl(url)) {
            throw new DuplicateUrlException("Esta url ya existe");
        }

        Website newWebsite = new Website(url, name);
        websiteRepository.save(newWebsite);
    }

    public List<Website> findAll(){
       return List.copyOf(websiteRepository.findAll());
    }

    @Transactional
    public void remove(String url){
        url = normalizeUrl(url);
        Website website = websiteRepository.findByUrl(url).orElseThrow(
                () -> new NotExistsException("No hay ningun website vinculada con esta url"));

        auditRepository.deleteByWebsite(website);
        websiteRepository.delete(website);
    }

    public List<Website> filterByDomain(String domain){
        String domainNormalized = domain.trim().toLowerCase();
        return websiteRepository.findByUrlContainingOrderByCreatedAtAsc(domainNormalized);
    }

    public Optional<Website> findByUrl(String url){
        String urlNormalize = normalizeUrl(url);
        return websiteRepository.findByUrl(urlNormalize);
    }

    private String normalizeUrl(String url){
        url = url.trim();
        if (url.isBlank()) throw new InvalidUrlException("La url esta vacia");
        if (!url.contains("://")) url = "https://" + url;
        URI uri;

        try {
             uri = new URI(url);
        } catch (URISyntaxException e) {
            throw new InvalidUrlException("la url no es valida");
        }

        String host = uri.getHost();
        if (host == null) throw new InvalidUrlException("La url no puede estar vacia");

        String esquema = uri.getScheme();
        esquema = esquema.toLowerCase();
        if(!esquema.equals("http") && !esquema.equals("https")) {
            throw new InvalidUrlException("La url debe empezar por http o https");
        }
        host = host.toLowerCase();
        String path = uri.getPath();
        if(path.endsWith("/")) path = path.substring(0, path.length() - 1);

        // se descartan puerto y query; añadirlos si alguna web los necesita
        return esquema + "://" + host + path;
    }
}
