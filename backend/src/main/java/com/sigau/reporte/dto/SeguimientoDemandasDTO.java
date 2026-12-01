
package com.sigau.reporte.dto;

public class SeguimientoDemandasDTO {

    private Long demandasAbiertas;
    private Double antiguedadPromedioDias;
    private Long antiguedadMaximaDias;
    private Long demandasVencidas;
    private Double tiempoPromedioResolucionDias;

    public Long getDemandasAbiertas() {
        return demandasAbiertas;
    }

    public void setDemandasAbiertas(Long demandasAbiertas) {
        this.demandasAbiertas = demandasAbiertas;
    }

    public Double getAntiguedadPromedioDias() {
        return antiguedadPromedioDias;
    }

    public void setAntiguedadPromedioDias(Double antiguedadPromedioDias) {
        this.antiguedadPromedioDias = antiguedadPromedioDias;
    }

    public Long getAntiguedadMaximaDias() {
        return antiguedadMaximaDias;
    }

    public void setAntiguedadMaximaDias(Long antiguedadMaximaDias) {
        this.antiguedadMaximaDias = antiguedadMaximaDias;
    }

    public Long getDemandasVencidas() {
        return demandasVencidas;
    }

    public void setDemandasVencidas(Long demandasVencidas) {
        this.demandasVencidas = demandasVencidas;
    }

    public Double getTiempoPromedioResolucionDias() {
        return tiempoPromedioResolucionDias;
    }

    public void setTiempoPromedioResolucionDias(Double tiempoPromedioResolucionDias) {
        this.tiempoPromedioResolucionDias = tiempoPromedioResolucionDias;
    }
}
