package com.techlab.proyecto_entrega_final.dto;

public class ProductoPedidoResponse {

    private int id;
    private String nombre;

    public ProductoPedidoResponse() {
    }

    public ProductoPedidoResponse(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
