package com.pos_magistral.app.entidades;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "recetas")
public class receta {
    @Id private String id;
    private String comidaId;
    private String ingredienteId;
    private double cantidadPorPlato;
    public receta() {}
    public receta(String comidaId, String ingredienteId, double cantidadPorPlato){this.comidaId=comidaId;this.ingredienteId=ingredienteId;this.cantidadPorPlato=cantidadPorPlato;}
    public String getId(){return id;} public void setId(String id){this.id=id;}
    public String getComidaId(){return comidaId;} public void setComidaId(String comidaId){this.comidaId=comidaId;}
    public String getIngredienteId(){return ingredienteId;} public void setIngredienteId(String ingredienteId){this.ingredienteId=ingredienteId;}
    public double getCantidadPorPlato(){return cantidadPorPlato;} public void setCantidadPorPlato(double cantidadPorPlato){this.cantidadPorPlato=cantidadPorPlato;}
}
