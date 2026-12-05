/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.modelo;

/**
 *
 * @author Teo
 */
public class ConsolaVideojuegos extends EquipoReparacion {
    
    private int cantidadControles;
    
    public ConsolaVideojuegos(String nombreCliente, String fallaReportada, String urgencia, int horasManoObra, boolean respaldoDatos, boolean limpiezaInterna, int cantidadControles){
        
        super(nombreCliente, fallaReportada, urgencia, horasManoObra, respaldoDatos, limpiezaInterna);
        setCantidadControles(cantidadControles);
    }
    
    public int getCantidadControles(){
        return cantidadControles;
    }
    
    public void setCantidadControles(int cantidadControles){
        if(cantidadControles < 0 || cantidadControles > 4){
            throw new IllegalArgumentException("La cantidad de controles debe estar entre 0 y 4.");
        }
        this.cantidadControles = cantidadControles;
    }
    
    @Override
    public double calcularPresupuesto(){
        double subtotalEquipo = (getHorasManoObra() * 300.0) + (cantidadControles * 150.0);
        return aplicarCargosYGarantia(subtotalEquipo);
    }
    
    @Override
    public String getEspecificacionTecnica(){
        String controlesTexto = (cantidadControles == 1) ? "1 control" : cantidadControles + " controles";
        return "Consola de Videojuegos (" + controlesTexto + ")";
    }
    
    
}
