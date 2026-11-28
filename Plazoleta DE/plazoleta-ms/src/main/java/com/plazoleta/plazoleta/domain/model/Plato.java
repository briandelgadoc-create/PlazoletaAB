package com.plazoleta.plazoleta.domain.model;

import com.plazoleta.plazoleta.domain.exception.DatosInvalidosException;

public class Plato {

    private final Long id;
    private final String nombre;
    private final String urlImagen;
    private final Long idCategoria;
    private final Long idRestaurante;
    private Integer precio;
    private String descripcion;
    private boolean activo;

    public Plato(Long id, String nombre, Integer precio, String descripcion, String urlImagen, Long idCategoria,
                 Long idRestaurante, boolean activo) {
        exigirTexto(nombre, "El nombre del plato es obligatorio");
        exigirTexto(descripcion, "La descripción es obligatoria");
        exigirTexto(urlImagen, "La URL de la imagen es obligatoria");
        validarPrecio(precio);
        if (idCategoria == null) {
            throw new DatosInvalidosException("La categoría es obligatoria");
        }
        if (idRestaurante == null) {
            throw new DatosInvalidosException("El restaurante es obligatorio");
        }
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.descripcion = descripcion;
        this.urlImagen = urlImagen;
        this.idCategoria = idCategoria;
        this.idRestaurante = idRestaurante;
        this.activo = activo;
    }

    private static void exigirTexto(String valor, String mensaje) {
        if (valor == null || valor.isBlank()) throw new DatosInvalidosException(mensaje);
    }

    private static void validarPrecio(Integer precio) {
        if (precio == null || precio <= 0) {
            throw new DatosInvalidosException("El precio debe ser un número entero positivo mayor a 0");
        }
    }

    /** HU 4: solo se pueden modificar el precio y la descripción. */
    public void actualizar(Integer nuevoPrecio, String nuevaDescripcion) {
        validarPrecio(nuevoPrecio);
        exigirTexto(nuevaDescripcion, "La descripción es obligatoria");
        this.precio = nuevoPrecio;
        this.descripcion = nuevaDescripcion;
    }

    /** HU 7: habilitar o deshabilitar el plato. */
    public void cambiarEstado(boolean activo) {
        this.activo = activo;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public Integer getPrecio() { return precio; }
    public String getDescripcion() { return descripcion; }
    public String getUrlImagen() { return urlImagen; }
    public Long getIdCategoria() { return idCategoria; }
    public Long getIdRestaurante() { return idRestaurante; }
    public boolean isActivo() { return activo; }
}
