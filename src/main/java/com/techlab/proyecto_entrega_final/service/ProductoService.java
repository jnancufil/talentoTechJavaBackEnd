package com.techlab.proyecto_entrega_final.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.techlab.proyecto_entrega_final.dto.ProductoConCategoria;
import com.techlab.proyecto_entrega_final.excepciones.ProductoDuplicadoException;
import com.techlab.proyecto_entrega_final.excepciones.ProductoNoEncontradoException;
import com.techlab.proyecto_entrega_final.model.Categoria;
import com.techlab.proyecto_entrega_final.model.Producto;
import com.techlab.proyecto_entrega_final.repositorios.CategoriaRepository;
import com.techlab.proyecto_entrega_final.repositorios.ProductoRepository;
import com.techlab.proyecto_entrega_final.util.Validador;



@Service
public class ProductoService {

    private final ProductoRepository repository;
    private final CategoriaRepository categoriaRepository;

    public ProductoService(ProductoRepository repository, CategoriaRepository categoriaRepository) {
        this.repository = repository;
        this.categoriaRepository = categoriaRepository;
    }

    // GET /productos
    public List<Producto> listarTodos() {
        return repository.findAll();
    }

    // GET /productos/{id}
    public Producto obtenerPorId(int id) {
        Optional<Producto> resultado = repository.findById(id);
        if (resultado.isEmpty()) {
            throw new ProductoNoEncontradoException("No se encontro un producto con el id " + id);
        }
        return resultado.get();
    }

    // POST /productos
    // La regla de nombre repetido se vuelve a agregar en el paso 18.
    public Producto guardar(Producto p) {
        Validador.validarNombre(p.getNombre());
        Validador.validarPrecio(p.getPrecio());
        Validador.validarStock(p.getStock());

        // Regla de negocio: no puede haber dos productos con el mismo nombre (409)
        if (repository.existsByNombreIgnoreCase(p.getNombre())) {
            throw new ProductoDuplicadoException("Ya existe un producto con el nombre " + p.getNombre());
        }
        p.setId(0);
        p.setCategoria(obtenerCategoria(p));
        return repository.save(p);
    }

    // PUT /productos/{id}
    public Producto actualizar(int id, Producto datos) {
        // Si el id no existe, obtenerPorId lanza la excepción y no se modifica nada
        Producto p = obtenerPorId(id);

        Validador.validarNombre(datos.getNombre());
        Validador.validarPrecio(datos.getPrecio());
        Validador.validarStock(datos.getStock());

        // El nombre puede repetirse solo si es el del mismo producto
        if (repository.existsByNombreIgnoreCaseAndIdNot(datos.getNombre(), id)) {
            throw new ProductoDuplicadoException("Ya existe un producto con el nombre " + datos.getNombre());
        }

        p.setNombre(datos.getNombre());
        p.setPrecio(datos.getPrecio());
        p.setStock(datos.getStock());
        p.setCategoria(obtenerCategoria(datos));

        // Como p ya tiene un id existente, save() hace un UPDATE
        return repository.save(p);
    }

    // DELETE /productos/{id}
    public void eliminar(int id) {
        // Primero se busca, así un id inexistente responde 404
        Producto p = obtenerPorId(id);
        repository.delete(p);
    }

    // GET /productos/categoria/{categoria}
    // Versión temporal: recorre los productos de la base.
    // En el paso 16 se reemplaza por una consulta que filtra en la base.
    public List<Producto> listarPorCategoria(String categoria) {
        return repository.findByCategoriaNombre(categoria);
    }

    // Comprueba que la categoría enviada exista en la base y la devuelve completa
    private Categoria obtenerCategoria(Producto p) {
        if (p.getCategoria() == null) {
            throw new IllegalArgumentException("La categoría es obligatoria.");
        }
        int idCategoria = p.getCategoria().getId();
        Optional<Categoria> resultado = categoriaRepository.findById(idCategoria);
        if (resultado.isEmpty()) {
            throw new IllegalArgumentException("No existe la categoría con id " + idCategoria);
        }
        return resultado.get();
    }

    // Clase 14 //

    // GET /productos?nombre=cafe
    public List<Producto> buscarPorNombre(String texto) {
        return repository.findByNombreContainingIgnoreCase(texto);
    }

    // GET /productos/valor-inventario
    public BigDecimal calcularValorInventario() {
        BigDecimal valor = repository.calcularValorInventario();
        if (valor == null) {
            return BigDecimal.ZERO;
        }
        return valor;
    }

    // GET /productos/con-categoria
    public List<ProductoConCategoria> listarConCategoria() {
        return repository.listarConCategoria();
    }

    // Lo usa PedidoService: resta las unidades vendidas y guarda el producto.
    // El stock ya se validó antes, por eso aquí no se vuelve a comprobar.
    public void descontarStock(Producto p, int cantidad) {
        p.setStock(p.getStock() - cantidad);
        repository.save(p);
    }
}
