package com.plazoleta.plazoleta.domain.usecase;

import com.plazoleta.plazoleta.domain.api.PlatoServicePort;
import com.plazoleta.plazoleta.domain.exception.AccesoDenegadoException;
import com.plazoleta.plazoleta.domain.exception.CategoriaNoEncontradaException;
import com.plazoleta.plazoleta.domain.exception.PlatoNoEncontradoException;
import com.plazoleta.plazoleta.domain.exception.RestauranteNoEncontradoException;
import com.plazoleta.plazoleta.domain.model.PageResult;
import com.plazoleta.plazoleta.domain.model.Paginacion;
import com.plazoleta.plazoleta.domain.model.Plato;
import com.plazoleta.plazoleta.domain.model.Restaurante;
import com.plazoleta.plazoleta.domain.spi.CategoriaPersistencePort;
import com.plazoleta.plazoleta.domain.spi.PlatoPersistencePort;
import com.plazoleta.plazoleta.domain.spi.RestaurantePersistencePort;
import com.plazoleta.plazoleta.domain.spi.UsuarioAutenticadoPort;

public class PlatoUseCase implements PlatoServicePort {

    private final PlatoPersistencePort platoPersistence;
    private final RestaurantePersistencePort restaurantePersistence;
    private final CategoriaPersistencePort categoriaPersistence;
    private final UsuarioAutenticadoPort usuarioAutenticado;

    public PlatoUseCase(PlatoPersistencePort platoPersistence, RestaurantePersistencePort restaurantePersistence,
                        CategoriaPersistencePort categoriaPersistence, UsuarioAutenticadoPort usuarioAutenticado) {
        this.platoPersistence = platoPersistence;
        this.restaurantePersistence = restaurantePersistence;
        this.categoriaPersistence = categoriaPersistence;
        this.usuarioAutenticado = usuarioAutenticado;
    }

    /** HU 3: solo el propietario del restaurante crea platos; el plato queda activo. */
    @Override
    public Plato crear(Plato plato) {
        verificarPropietario(plato.getIdRestaurante());
        categoriaPersistence.buscarPorId(plato.getIdCategoria())
                .orElseThrow(() -> new CategoriaNoEncontradaException(plato.getIdCategoria()));
        plato.cambiarEstado(true);
        return platoPersistence.guardar(plato);
    }

    /** HU 4: solo precio y descripción, y solo en platos del propio restaurante. */
    @Override
    public Plato actualizar(Long idPlato, Integer precio, String descripcion) {
        Plato plato = buscarPlato(idPlato);
        verificarPropietario(plato.getIdRestaurante());
        plato.actualizar(precio, descripcion);
        return platoPersistence.guardar(plato);
    }

    /** HU 7: habilitar o deshabilitar un plato del propio restaurante. */
    @Override
    public Plato cambiarEstado(Long idPlato, boolean activo) {
        Plato plato = buscarPlato(idPlato);
        verificarPropietario(plato.getIdRestaurante());
        plato.cambiarEstado(activo);
        return platoPersistence.guardar(plato);
    }

    /** HU 10: menú paginado, filtrable por categoría. Solo platos activos. */
    @Override
    public PageResult<Plato> listarPorRestaurante(Long idRestaurante, Long idCategoria, int pagina, int tamanio) {
        Paginacion.validar(pagina, tamanio);
        restaurantePersistence.buscarPorId(idRestaurante)
                .orElseThrow(() -> new RestauranteNoEncontradoException(idRestaurante));
        return platoPersistence.listarActivosPorRestaurante(idRestaurante, idCategoria, pagina, tamanio);
    }

    private Plato buscarPlato(Long idPlato) {
        return platoPersistence.buscarPorId(idPlato).orElseThrow(() -> new PlatoNoEncontradoException(idPlato));
    }

    private void verificarPropietario(Long idRestaurante) {
        Restaurante restaurante = restaurantePersistence.buscarPorId(idRestaurante)
                .orElseThrow(() -> new RestauranteNoEncontradoException(idRestaurante));
        if (!restaurante.getIdPropietario().equals(usuarioAutenticado.obtenerId())) {
            throw new AccesoDenegadoException("No eres el propietario de este restaurante");
        }
    }
}
