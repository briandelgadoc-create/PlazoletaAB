package com.plazoleta.plazoleta.domain.usecase;

import com.plazoleta.plazoleta.domain.api.EmpleadoServicePort;
import com.plazoleta.plazoleta.domain.exception.AccesoDenegadoException;
import com.plazoleta.plazoleta.domain.exception.RestauranteNoEncontradoException;
import com.plazoleta.plazoleta.domain.model.DatosEmpleado;
import com.plazoleta.plazoleta.domain.model.Restaurante;
import com.plazoleta.plazoleta.domain.spi.EmpleadoRestaurantePersistencePort;
import com.plazoleta.plazoleta.domain.spi.RestaurantePersistencePort;
import com.plazoleta.plazoleta.domain.spi.UsuarioAutenticadoPort;
import com.plazoleta.plazoleta.domain.spi.UsuarioClientPort;

public class EmpleadoUseCase implements EmpleadoServicePort {

    private final RestaurantePersistencePort restaurantePersistence;
    private final EmpleadoRestaurantePersistencePort empleadoRestaurantePersistence;
    private final UsuarioClientPort usuarioClient;
    private final UsuarioAutenticadoPort usuarioAutenticado;

    public EmpleadoUseCase(RestaurantePersistencePort restaurantePersistence,
                           EmpleadoRestaurantePersistencePort empleadoRestaurantePersistence,
                           UsuarioClientPort usuarioClient, UsuarioAutenticadoPort usuarioAutenticado) {
        this.restaurantePersistence = restaurantePersistence;
        this.empleadoRestaurantePersistence = empleadoRestaurantePersistence;
        this.usuarioClient = usuarioClient;
        this.usuarioAutenticado = usuarioAutenticado;
    }

    /** HU 6: solo el propietario del restaurante crea cuentas de empleados de su restaurante. */
    @Override
    public Long crearEmpleado(Long idRestaurante, DatosEmpleado datos) {
        Restaurante restaurante = restaurantePersistence.buscarPorId(idRestaurante)
                .orElseThrow(() -> new RestauranteNoEncontradoException(idRestaurante));
        if (!restaurante.getIdPropietario().equals(usuarioAutenticado.obtenerId())) {
            throw new AccesoDenegadoException("Solo el propietario del restaurante puede crear empleados");
        }
        Long idEmpleado = usuarioClient.crearEmpleado(datos);
        empleadoRestaurantePersistence.guardar(idRestaurante, idEmpleado);
        return idEmpleado;
    }
}
