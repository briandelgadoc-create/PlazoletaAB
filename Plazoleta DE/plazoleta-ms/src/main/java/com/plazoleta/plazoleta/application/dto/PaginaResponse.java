package com.plazoleta.plazoleta.application.dto;

import com.plazoleta.plazoleta.domain.model.PageResult;

import java.util.List;
import java.util.function.Function;

public record PaginaResponse<T>(List<T> contenido, int pagina, int tamanio, long totalElementos, int totalPaginas) {

    public static <D, R> PaginaResponse<R> de(PageResult<D> resultado, Function<D, R> conversor) {
        return new PaginaResponse<>(resultado.getContenido().stream().map(conversor).toList(),
                resultado.getPagina(), resultado.getTamanio(), resultado.getTotalElementos(),
                resultado.getTotalPaginas());
    }
}
