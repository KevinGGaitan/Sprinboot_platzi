package com.platzi.play.persistence.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;


//Entidad que representa la tabla de películas en la base de datos
@Entity 
@Table(name = "platzi_play_peliculas")
public class MovieEntity {
    //Atributos de la entidad
    @JsonPropertyOrder({"id", "titulo", "duracion", "genero", "fechaEstreno", "clasificacion", "estado"})
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY) //indica que el id es autoincrementable
    private long id;
    //@Colum indica que es una columna de la tabla, nullable indica si puede ser nulo, length indica el tamaño maximo, unique indica si es unico
    @Column(nullable = false, length = 150, unique = true)
    private String titulo;
    @Column(nullable = false, precision = 3)
    private Integer duracion;

    @Column(nullable = false, length = 50)
    private String genero; 
    @Column(name = "fecha_estreno")
    private LocalDate fechaEstreno;
    @Column(precision = 3, scale = 2) 
    private BigDecimal clasificacion;  
    @Column (length = 1, nullable = false)
    private String estado;
    
    

    //constructores
    public MovieEntity(){} //Cosntructor vacio 
    public MovieEntity(Long id, String titulo, Integer duracion, String genero, LocalDate fechaEstreno, BigDecimal clasificacion,
            String estado) {
 
        this.id = id;
        this.titulo = titulo;
        this.duracion = duracion; 
        this.genero = genero;
        this.fechaEstreno = fechaEstreno; 
        this.clasificacion = clasificacion;
        this.estado = estado;
    }    

    //Getters and setter
    public String getTitulo() {
        return titulo;
    }
    public void setTitulo(String titulo) {
        this.titulo = titulo; 
    }

    public Integer getDuracion() {
        return duracion;
    }
    public void setDuracion(Integer duracion) {
        this.duracion = duracion;
    }

    public String getGenero() {
        return genero;
    }
    public void setGenero(String genero) {
        this.genero = genero;
    }

    public LocalDate getFechaEstreno() {
        return fechaEstreno;
    }
    public void setFechaEstreno(LocalDate fechaEstreno) {
        this.fechaEstreno = fechaEstreno;
    }

    public BigDecimal getClasificacion() {
        return clasificacion;
    }
    public void setClasificacion(BigDecimal clasificacion) {
        this.clasificacion = clasificacion;
    }

    public String getEstado() {
        return estado;
    }
    public void setEstado(String estado) {
        this.estado = estado;
    }
    public long getId() {
        return id;
    }
    public void setId(long id) {
        this.id = id;
    }
}
