package com.plazoleta.plazoleta.domain.usecase;

import com.plazoleta.plazoleta.domain.api.RestauranteServicePort;
import com.plazoleta.plazoleta.domain.exception.ConflictoException;
import com.plazoleta.plazoleta.domain.exception.DatosInvalidosException;
import com.plazoleta.plazoleta.domain.model.PageResult;
import com.plazoleta.plazoleta.domain.model.Paginacion;
import com.plazoleta.plazoleta.domain.model.Restaurante;
import com.plazoleta.plazoleta.domain.model.UsuarioExterno;
import com.plazoleta.plazoleta.domain.spi.RestaurantePersistencePort;
import com.plazoleta.plazoleta.domain.spi.UsuarioClientPort;

public class RestauranteUseCase implements RestauranteServicePort {

    private static final String ROL_PROPIETARIO = "PROPIETARIO";

    private final RestaurantePersistencePort restaurantePersistence;
    private final UsuarioClientPort usuarioClient;

    public RestauranteUseCase(RestaurantePersistencePort restaurantePersistence, UsuarioClientPort usuarioClient) {
        this.restaurantePersistence = restaurantePersistence;
        this.usuarioClient = usuarioClient;
    }

    /** HU 2: el id del usuario debe corresponder a un usuario con rol PROPIETARIO. */
    @Override
    public Restaurante crear(Restaurante restaurante) {
        UsuarioExterno propietario = usuarioClient.obtenerUsuario(restaurante.getIdPropietario());
        if (!ROL_PROPIETARIO.equals(propietario.getRol())) {
            throw new DatosInvalidosException("El usuario " + restaurante.getIdPropietario() + " no tiene el rol PROPIETARIO");
        }
        if (restaurantePersistence.existePorNit(restaurante.getNit())) {
            throw new ConflictoException("Ya existe un restaurante con el NIT " + restaurante.getNit());
        }
        return restaurantePersistence.guardar(restaurante);
    }

    /** HU 9: orden alfabético y paginado. */
    @Override
    public PageResult<Restaurante> listar(int pagina, int tamanio) {
        Paginacion.validar(pagina, tamanio);
        return restaurantePersistence.listar(pagina, tamanio);
    }
}
