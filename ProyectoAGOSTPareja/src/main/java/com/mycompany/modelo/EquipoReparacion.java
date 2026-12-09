/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.modelo;

/**
 *
 * @author Teo
 */
public abstract class EquipoReparacion {
    
    private static int contadorOrden = 100;
    
    private final String codigoOrden;
    private String nombreCliente;
    private String fallaReportada;
    private String estado;
    private String urgencia;
    private int horasManoObra;
    private boolean respaldoDatos;
    private boolean limpiezaInterna;
    
    public EquipoReparacion(String nombreCliente, String fallaReportada, String urgencia, int horasManoObra, boolean respaldoDatos, boolean limpiezaInterna){
        
        this.codigoOrden = "ORD-" + (++contadorOrden);
        setNombreCliente(nombreCliente);
        setFallaReportada(fallaReportada);
        this.estado = "RECIBIDO";
        setUrgencia(urgencia);
        setHorasManoObra(horasManoObra);
        this.respaldoDatos = respaldoDatos;
        this.limpiezaInterna = limpiezaInterna;   
    }
    
    public String getCodigoOrden(){
        return codigoOrden;
    }
    
    public String getNombreCliente(){
        return nombreCliente;
    }
    
    public void setNombreCliente(String nombreCliente){
        if (nombreCliente == null || nombreCliente.trim().isEmpty()){
            throw new IllegalArgumentException("El nombre del cliente no puede estar vacío.");   
        }
        this.nombreCliente = nombreCliente.trim();
    }
    
    public String getFallaReportada(){
        return fallaReportada;
    }
    
    public void setFallaReportada(String fallaReportada){
        if(fallaReportada == null || fallaReportada.trim().length() < 5){
            throw new IllegalArgumentException("La falla reportada debe tener al menos 5 caracteres.");
        }
        this.fallaReportada = fallaReportada.trim();
    }
    
    public String getEstado(){
        return estado;
    }
    
    public void setEstado(String estado){
        if (estado == null){
            throw new IllegalArgumentException("El estado no puede ser nulo.");
        }
        String normalizado = estado.trim().toUpperCase();
        if (!normalizado.equals("RECIBIDO")
                && !normalizado.equals("EN_DIAGNOSTICO")
                && !normalizado.equals("LISTO_ENTREGA")){
            throw new IllegalArgumentException("Estado inválido: " + estado);
        }
        this.estado = normalizado;
    }
    
    public String getUrgencia(){
        return urgencia;
    }
    
    public void setUrgencia(String urgencia){
        if (urgencia == null){
            throw new IllegalArgumentException("La urgencia no puede ser nula.");
        }
        String normalizada = urgencia.trim().toUpperCase();
        if(!normalizada.equals("NORMAL")
                && !normalizada.equals("PRIORITARIO")
                && !normalizada.equals("GARANTIA")) {
            throw new IllegalArgumentException("Urgencia inválida: " + urgencia);
        }
        this.urgencia = normalizada;
    }
    
    public int getHorasManoObra(){
        return horasManoObra;
    }
    
    public void setHorasManoObra(int horasManoObra){
        if(horasManoObra < 1 || horasManoObra > 40){
            throw new IllegalArgumentException("Las horas de mano de obra deben estar entre 1 y 40.");
        }
        this.horasManoObra = horasManoObra;
    }
    
    public boolean isRespaldoDatos(){
        return respaldoDatos;
    }
    
    public void setRespaldoDatos(boolean respaldoDatos){
        this.respaldoDatos = respaldoDatos;
    }
    
    public boolean isLimpiezaInterna(){
        return limpiezaInterna;
    }
    
    public void setLimpiezaInterna(boolean limpiezaInterna){
        this.limpiezaInterna = limpiezaInterna;
    }
    
    protected double aplicarCargosYGarantia(double subtotalEquipo){
        if("GARANTIA".equals(this.urgencia)){
            return 0.0;
        }
        
        double subtotal = subtotalEquipo;
        if(this.respaldoDatos){
            subtotal += 200.0;
        }
        if (this.limpiezaInterna) {
            subtotal += 150.0;
        }
        if ("PRIORITARIO".equals(this.urgencia)) {
            subtotal *= 1.25;
        }
        return subtotal;
    }
    
    public abstract double calcularPresupuesto();

    public abstract String getEspecificacionTecnica();
    
    
}