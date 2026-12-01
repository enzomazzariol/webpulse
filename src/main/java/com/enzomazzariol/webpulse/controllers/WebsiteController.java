package com.enzomazzariol.webpulse.controllers;

import com.enzomazzariol.webpulse.entities.Website;
import com.enzomazzariol.webpulse.dtos.CreateWebsiteRequest;
import com.enzomazzariol.webpulse.services.WebsiteService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/websites")
public class WebsiteController {

    private final WebsiteService websiteService;

    public WebsiteController(WebsiteService websiteService){
        this.websiteService = websiteService;
    }

    @GetMapping
    List<Website> todos(){
        return websiteService.findAll();
    }

    @GetMapping("/search")
    List<Website> searchByDomain(@RequestParam String domain){
        return websiteService.filterByDomain(domain);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    void crear(@RequestBody CreateWebsiteRequest website){
        websiteService.add(website.url(), website.name());
    }

    @DeleteMapping
    void borrar(@RequestParam String url){
        websiteService.remove(url);
    }
}
