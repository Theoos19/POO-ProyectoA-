/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.servicio;

import com.mycompany.modelo.EquipoReparacion;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Teo
 */


public class GestorTaller {
    
    private final List<EquipoReparacion> ordenes;
    
    public GestorTaller(){
        this.ordenes = new ArrayList<>();
    }
    
    public void registrarOrden(EquipoReparacion equipo){
        if(equipo == null){
            throw new IllegalArgumentException("El equipo no puede ser nulo.");
        }
        ordenes.add(equipo);
    }
    
    public List<EquipoReparacion> obtenerTodas(){
        return new ArrayList<>(ordenes);
    }
    
    public List<EquipoReparacion> filtrarPorEstado(String estado){
        List<EquipoReparacion> resultado = new ArrayList<>();
        if(estado == null || estado.equalsIgnoreCase("TODOS")){
            resultado.addAll(ordenes);
            return resultado;
        }
        for(EquipoReparacion equipo : ordenes){
            if(estado.equalsIgnoreCase(equipo.getEstado())){
                resultado.add(equipo);
            }
        }
        return resultado;
    }
    
    public double calcularRecaudacionTotal(){
        double total = 0.0;
        for(EquipoReparacion equipo : ordenes){
            total += equipo.calcularPresupuesto();
        }
        return total;
    }
    
    
}
