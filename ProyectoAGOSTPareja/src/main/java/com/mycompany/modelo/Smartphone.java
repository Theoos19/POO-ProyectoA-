/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.modelo;

/**
 *
 * @author Teo
 */
public class Smartphone extends EquipoReparacion {
    
    private String sistemaOperativo;
    private boolean cambioPantalla;
    
    public Smartphone(String nombreCliente, String fallaReportada, String urgencia, int horasManoObra, boolean respaldoDatos, boolean limpiezaInterna, String sistemaOperativo, boolean cambioPantalla){
        super(nombreCliente, fallaReportada, urgencia, horasManoObra, respaldoDatos, limpiezaInterna);
        setSistemaOperativo(sistemaOperativo);
        setCambioPantalla(cambioPantalla);
    }
    
    public String getSistemaOperativo(){
        return sistemaOperativo;
    }
    
    public void setSistemaOperativo(String sistemaOperativo){
        if(sistemaOperativo == null){
            throw new IllegalArgumentException("El sistema operativo no puede ser nulo.");
        }
        String limpio = sistemaOperativo.trim();
        if(limpio.equalsIgnoreCase("Android")){
            this.sistemaOperativo = "Android";
        }else if (limpio.equalsIgnoreCase("iOS")){
            this.sistemaOperativo = "iOS";
        }else{
            throw new IllegalArgumentException("Sistema operativo inválido: debe ser Android o iOS.");
        }
    }
    
    public boolean isCambioPantalla(){
        return cambioPantalla;
    }
    
    public void setCambioPantalla(boolean cambioPantalla){
        this.cambioPantalla = cambioPantalla;
    }
    
    @Override
    public double calcularPresupuesto(){
        double subtotalEquipo = (getHorasManoObra() * 250.0) + (cambioPantalla ? 1800.0 : 0.0);
        return aplicarCargosYGarantia(subtotalEquipo);
    }
    
    @Override
    public String getEspecificacionTecnica(){
        String pantallaTexto = cambioPantalla ? "Con cambio de pantalla" : "Sin cambio de pantalla";
        return "Smartphone (" + sistemaOperativo + ") - " + pantallaTexto;
    }
    
    
}
