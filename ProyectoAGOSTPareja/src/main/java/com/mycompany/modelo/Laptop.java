/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.modelo;

/**
 *
 * @author Teo
 */
public class Laptop extends EquipoReparacion {
    
    private boolean esGamer;
    private boolean requiereRepuestoImportado;
    
    public Laptop(String nombreCliente, String fallaReportada, String urgencia, int horasManoObra, boolean respaldoDatos, boolean limpiezaInterna, boolean esGamer, boolean requiereRepuestoImportado){
        
        super(nombreCliente, fallaReportada, urgencia, horasManoObra, respaldoDatos, limpiezaInterna);
        setEsGamer(esGamer);
        setRequiereRepuestoImportado(requiereRepuestoImportado);
    }
    
    public boolean isEsGamer(){
        return esGamer;
    }
    
    public void setEsGamer(boolean esGamer){
        this.esGamer = esGamer;
    }
    
    public boolean isRequiereRepuestoImportado(){
        return requiereRepuestoImportado;
    }
    
    public void setRequiereRepuestoImportado(boolean requiereRepuestoImportado){
        this.requiereRepuestoImportado = requiereRepuestoImportado;
    }
    
    @Override
    public double calcularPresupuesto(){
        double tarifaHora = esGamer ? 500.0 : 350.0;
        double subtotalEquipo = (getHorasManoObra() * tarifaHora) + (requiereRepuestoImportado ? 1200.0 : 0.0);
        return aplicarCargosYGarantia(subtotalEquipo);
    }
    
    @Override
    public String getEspecificacionTecnica(){
        String tipoLaptop = esGamer ? "Gamer" : "Estándar";
        String repuestoTexto = requiereRepuestoImportado ? "Requiere repuesto importado" : "Sin repuesto importado";
        return "Laptop (" + tipoLaptop + ") - " + repuestoTexto;
    }
    
}
