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

import java.util.*;

@Service
public class WebsiteService {
    private final WebsiteRepository websiteRepository;
    private final AuditRepository auditRepository;

    public WebsiteService(WebsiteRepository websiteRepository, AuditRepository auditRepository){
        this.websiteRepository = websiteRepository;
        this.auditRepository = auditRepository;
    }

    public void add(String url, String nombre){

        if(url == null){
            throw new InvalidUrlException("la url es obligatoria");
        } else if (nombre == null) {
            throw new InvalidNameException("El nombre es obligatorio");
        }

        url = url.trim().toLowerCase();
        if (url.isBlank()){
            throw new InvalidUrlException("La url esta vacia");
        } else if (websiteRepository.existsByUrl(url)) {
            throw new DuplicateUrlException("Esta url ya existe");
        } else if (!url.startsWith("http://") && !url.startsWith("https://")){
            throw new InvalidUrlException("La url no es valida");
        }

        nombre = nombre.trim();
        if( nombre.isBlank()){
            throw new InvalidNameException("El nombre esta vacio");
        }

        Website newWebsite = new Website(url, nombre);
        websiteRepository.save(newWebsite);
    }

    public List<Website> findAll(){
       return List.copyOf(websiteRepository.findAll());
    }

    @Transactional
    public void remove(String url){
        url = url.trim().toLowerCase();
        Website website = websiteRepository.findByUrl(url).orElseThrow(
                () -> new NotExistsException("No hay ningun website vinculada con esta url"));

        auditRepository.deleteByWebsite(website);
        websiteRepository.delete(website);
    }

    public List<Website> filterByDomain(String domain){
        String domainNormalized = domain.trim().toLowerCase();
        return websiteRepository.findByUrlContainingOrderByFechaAltaAsc(domainNormalized);
    }

    public Optional<Website> findByUrl(String url){
        String urlNormalize = url.trim().toLowerCase();
        return websiteRepository.findByUrl(urlNormalize);
    }
}
