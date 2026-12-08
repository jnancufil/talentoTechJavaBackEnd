package com.techlab.proyecto_entrega_final.excepciones;

public class ProductoDuplicadoException extends RuntimeException {

    public ProductoDuplicadoException(String mensaje) {
        super(mensaje);
    }
}
