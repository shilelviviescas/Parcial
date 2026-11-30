package com.pos_magistral.app.entidades;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "ingredientes")
public class ingrediente {
    @Id private String id;
    private String nombre;
    private String unidad;
    private double existencia;
    private double minimo;
    public ingrediente() {}
    public ingrediente(String nombre, String unidad, double existencia, double minimo) { this.nombre=nombre; this.unidad=unidad; this.existencia=existencia; this.minimo=minimo; }
    public String getId(){return id;} public void setId(String id){this.id=id;}
    public String getNombre(){return nombre;} public void setNombre(String nombre){this.nombre=nombre;}
    public String getUnidad(){return unidad;} public void setUnidad(String unidad){this.unidad=unidad;}
    public double getExistencia(){return existencia;} public void setExistencia(double existencia){this.existencia=existencia;}
    public double getMinimo(){return minimo;} public void setMinimo(double minimo){this.minimo=minimo;}
    public boolean isBajoMinimo(){return existencia <= minimo;}
}
