package com.enzomazzariol.webpulse;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
public class Website {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String url;

    @Column(nullable = false)
    private String nombre;

    @Column
    private LocalDate fechaAlta;

    protected Website(Long id, String url, String nombre, LocalDate fechaAlta){}

    public Website(String url, String nombre){
        this.url = url.toLowerCase();
        this.nombre = nombre;
        this.fechaAlta = LocalDate.now();
    }

    public Website(String url, String nombre, LocalDate fechaAlta){
        this.url = url.toLowerCase();
        this.nombre = nombre;
        this.fechaAlta = fechaAlta;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url.toLowerCase();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre){
        this.nombre = nombre;
    }

    public LocalDate getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(LocalDate fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    @Override
    public String toString() {
        return "Sitio: " +
                "url: " + this.getUrl() + " | nombre: " + this.getNombre() + " | fecha alta: " + this.getFechaAlta();
    }

    @Override
    public boolean equals(Object o){
        if(this == o) return true;
        if(o == null || getClass() != o.getClass()) return false;
        Website website = (Website) o;
        return Objects.equals(url, website.url);
    }

    @Override
    public int hashCode(){
        return Objects.hash(url);
    }
}
