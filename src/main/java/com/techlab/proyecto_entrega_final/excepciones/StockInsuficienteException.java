package com.techlab.proyecto_entrega_final.excepciones;

public class StockInsuficienteException extends RuntimeException{
    
     public StockInsuficienteException(String mensaje) {
        super(mensaje);
    }
}