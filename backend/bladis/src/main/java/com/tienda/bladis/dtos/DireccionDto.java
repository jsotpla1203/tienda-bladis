package com.tienda.bladis.dtos;

public class DireccionDto {

    private String direccionEnvio;

    public DireccionDto() {
    }

    public DireccionDto(String direccionEnvio) {
        this.direccionEnvio = direccionEnvio;
    }

    public String getDireccionEnvio() {
        return direccionEnvio;
    }

    public void setDireccionEnvio(String direccionEnvio) {
        this.direccionEnvio = direccionEnvio;
    }
}
