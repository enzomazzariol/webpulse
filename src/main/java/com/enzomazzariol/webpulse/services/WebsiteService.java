package com.enzomazzariol.webpulse.services;

import com.enzomazzariol.webpulse.Website;
import com.enzomazzariol.webpulse.exceptions.DuplicateUrlException;
import com.enzomazzariol.webpulse.exceptions.InvalidNameException;
import com.enzomazzariol.webpulse.exceptions.InvalidUrlException;
import com.enzomazzariol.webpulse.exceptions.NotExistsException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
public class WebsiteService {
    private final Map<String, Website> websites = new LinkedHashMap<>();

    public void fillWebsites() {
        Website sitio1 = new Website("https://enzomazzariol.com", "enzo mazzariol", LocalDate.of(2025, 8, 25));
        Website sitio2 = new Website("https://google.com", "Mr Google");
        Website sitio3 = new Website("https://guarapomedia.com", "Guarapo Media LLC", LocalDate.of(2015, 3, 18));

        websites.put(sitio1.getUrl().toLowerCase(), sitio1);
        websites.put(sitio2.getUrl().toLowerCase(), sitio2);
        websites.put(sitio3.getUrl().toLowerCase(), sitio3);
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
        } else if (websites.containsKey(url)) {
            throw new DuplicateUrlException("Esta url ya existe");
        } else if (!url.startsWith("http://") && !url.startsWith("https://")){
            throw new InvalidUrlException("La url no es valida");
        }

        nombre = nombre.trim();
        if( nombre.isBlank()){
            throw new InvalidNameException("El nombre esta vacio");
        }

        Website newWebsite = new Website(url, nombre);
        websites.put(url, newWebsite);
    }

    public List<Website> findAll(){
       return List.copyOf(websites.values());
    }

    public void remove(String url){
        url = url.trim().toLowerCase();
        Website deleted = websites.remove(url);

        if(deleted == null) {
            throw new NotExistsException("La url no existe en la base de datos");
        }
    }

    public List<Website> filterByDomain(String domain){
        String domainNormalized = domain.trim().toLowerCase();
        return websites.values().stream().filter(w -> w.getUrl().contains(domainNormalized))
                    .sorted(Comparator.comparing(Website::getFechaAlta))
                    .toList();
    }

    public Optional<Website> findByUrl(String url){
        String urlNormalize = url.trim().toLowerCase();
        return Optional.ofNullable(websites.get(urlNormalize));
    }
}
