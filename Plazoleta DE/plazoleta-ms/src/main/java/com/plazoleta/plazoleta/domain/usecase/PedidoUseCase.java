package com.plazoleta.plazoleta.domain.usecase;

import com.plazoleta.plazoleta.domain.api.PedidoServicePort;
import com.plazoleta.plazoleta.domain.exception.AccesoDenegadoException;
import com.plazoleta.plazoleta.domain.exception.ConflictoException;
import com.plazoleta.plazoleta.domain.exception.DatosInvalidosException;
import com.plazoleta.plazoleta.domain.exception.PedidoNoEncontradoException;
import com.plazoleta.plazoleta.domain.exception.PlatoNoEncontradoException;
import com.plazoleta.plazoleta.domain.exception.RestauranteNoEncontradoException;
import com.plazoleta.plazoleta.domain.model.CambioEstadoPedido;
import com.plazoleta.plazoleta.domain.model.EstadoPedido;
import com.plazoleta.plazoleta.domain.model.PageResult;
import com.plazoleta.plazoleta.domain.model.Paginacion;
import com.plazoleta.plazoleta.domain.model.Pedido;
import com.plazoleta.plazoleta.domain.model.PedidoPlato;
import com.plazoleta.plazoleta.domain.model.Plato;
import com.plazoleta.plazoleta.domain.model.Restaurante;
import com.plazoleta.plazoleta.domain.model.UsuarioExterno;
import com.plazoleta.plazoleta.domain.spi.EmpleadoRestaurantePersistencePort;
import com.plazoleta.plazoleta.domain.spi.MensajeriaClientPort;
import com.plazoleta.plazoleta.domain.spi.PedidoPersistencePort;
import com.plazoleta.plazoleta.domain.spi.PinGeneratorPort;
import com.plazoleta.plazoleta.domain.spi.PlatoPersistencePort;
import com.plazoleta.plazoleta.domain.spi.RestaurantePersistencePort;
import com.plazoleta.plazoleta.domain.spi.TrazabilidadClientPort;
import com.plazoleta.plazoleta.domain.spi.UsuarioAutenticadoPort;
import com.plazoleta.plazoleta.domain.spi.UsuarioClientPort;

import java.time.LocalDateTime;
import java.util.List;

public class PedidoUseCase implements PedidoServicePort {

    private final PedidoPersistencePort pedidoPersistence;
    private final RestaurantePersistencePort restaurantePersistence;
    private final PlatoPersistencePort platoPersistence;
    private final EmpleadoRestaurantePersistencePort empleadoRestaurantePersistence;
    private final UsuarioClientPort usuarioClient;
    private final MensajeriaClientPort mensajeriaClient;
    private final UsuarioAutenticadoPort usuarioAutenticado;
    private final PinGeneratorPort pinGenerator;
    private final TrazabilidadClientPort trazabilidadClient;

    public PedidoUseCase(PedidoPersistencePort pedidoPersistence, RestaurantePersistencePort restaurantePersistence,
                         PlatoPersistencePort platoPersistence,
                         EmpleadoRestaurantePersistencePort empleadoRestaurantePersistence,
                         UsuarioClientPort usuarioClient, MensajeriaClientPort mensajeriaClient,
                         UsuarioAutenticadoPort usuarioAutenticado, PinGeneratorPort pinGenerator,
                         TrazabilidadClientPort trazabilidadClient) {
        this.pedidoPersistence = pedidoPersistence;
        this.restaurantePersistence = restaurantePersistence;
        this.platoPersistence = platoPersistence;
        this.empleadoRestaurantePersistence = empleadoRestaurantePersistence;
        this.usuarioClient = usuarioClient;
        this.mensajeriaClient = mensajeriaClient;
        this.usuarioAutenticado = usuarioAutenticado;
        this.pinGenerator = pinGenerator;
        this.trazabilidadClient = trazabilidadClient;
    }

    /** HU 11: pedido de platos de un mismo restaurante; queda PENDIENTE; un solo pedido en curso por cliente. */
    @Override
    public Pedido crear(Long idRestaurante, List<PedidoPlato> platos) {
        Long idCliente = usuarioAutenticado.obtenerId();
        restaurantePersistence.buscarPorId(idRestaurante)
                .orElseThrow(() -> new RestauranteNoEncontradoException(idRestaurante));
        Pedido pedido = new Pedido(null, idCliente, idRestaurante, LocalDateTime.now(), EstadoPedido.PENDIENTE,
                null, null, platos);
        for (PedidoPlato item : pedido.getPlatos()) {
            validarPlato(item.getIdPlato(), idRestaurante);
        }
        if (pedidoPersistence.clienteTienePedidoEnCurso(idCliente)) {
            throw new ConflictoException("Ya tienes un pedido en proceso. Espera a que sea entregado o cancelado");
        }
        Pedido guardado = pedidoPersistence.guardar(pedido);
        registrarCambio(guardado, null, null);
        return guardado;
    }

    /** HU 12: pedidos del restaurante del empleado, filtrados por estado y paginados. */
    @Override
    public PageResult<Pedido> listarPorEstado(EstadoPedido estado, int pagina, int tamanio) {
        Paginacion.validar(pagina, tamanio);
        Long idRestaurante = idRestauranteDelEmpleado();
        return pedidoPersistence.listarPorRestauranteYEstado(idRestaurante, estado, pagina, tamanio);
    }

    /** HU 13: el empleado se asigna al pedido (EmpleadoAsignado) y pasa a EN_PREPARACION. */
    @Override
    public Pedido asignarse(Long idPedido) {
        Pedido pedido = buscarPedidoDelRestauranteDelEmpleado(idPedido);
        EstadoPedido anterior = pedido.getEstado();
        Long idEmpleado = usuarioAutenticado.obtenerId();
        pedido.asignarChef(idEmpleado);
        Pedido guardado = pedidoPersistence.guardar(pedido);
        registrarCambio(guardado, anterior, idEmpleado);
        return guardado;
    }

    /** HU 14: pasa a LISTO, genera el PIN y avisa al cliente por SMS. Si el SMS falla, la operación se revierte. */
    @Override
    public Pedido notificarListo(Long idPedido) {
        Pedido pedido = buscarPedidoDelRestauranteDelEmpleado(idPedido);
        String pin = pinGenerator.generar();
        EstadoPedido anterior = pedido.getEstado();
        Long idEmpleado = usuarioAutenticado.obtenerId();
        pedido.marcarListo(idEmpleado, pin);
        Pedido guardado = pedidoPersistence.guardar(pedido);
        registrarCambio(guardado, anterior, idEmpleado);

        UsuarioExterno cliente = usuarioClient.obtenerUsuario(pedido.getIdCliente());
        mensajeriaClient.enviarSms(cliente.getCelular(),
                "Tu pedido #" + guardado.getId() + " está listo. Tu PIN de seguridad para reclamarlo es: " + pin);
        return guardado;
    }

    /** HU 15: el empleado del restaurante digita el PIN que recibió el cliente y el pedido pasa a ENTREGADO. */
    @Override
    public Pedido entregar(Long idPedido, String pin) {
        Pedido pedido = buscarPedidoDelRestauranteDelEmpleado(idPedido);
        EstadoPedido anterior = pedido.getEstado();
        pedido.entregar(pin);
        Pedido guardado = pedidoPersistence.guardar(pedido);
        registrarCambio(guardado, anterior, usuarioAutenticado.obtenerId());
        return guardado;
    }

    /** HU 16: el cliente cancela su pedido solo si sigue PENDIENTE. */
    @Override
    public Pedido cancelar(Long idPedido) {
        Pedido pedido = pedidoPersistence.buscarPorId(idPedido)
                .orElseThrow(() -> new PedidoNoEncontradoException(idPedido));
        EstadoPedido anterior = pedido.getEstado();
        pedido.cancelar(usuarioAutenticado.obtenerId());
        Pedido guardado = pedidoPersistence.guardar(pedido);
        registrarCambio(guardado, anterior, null);
        return guardado;
    }

    /** HU 17: deja un registro de cada cambio de estado. Si Trazabilidad falla, la operación se revierte. */
    private void registrarCambio(Pedido pedido, EstadoPedido anterior, Long idEmpleado) {
        Long idPropietario = restaurantePersistence.buscarPorId(pedido.getIdRestaurante())
                .map(Restaurante::getIdPropietario).orElse(null);
        trazabilidadClient.registrarCambioEstado(new CambioEstadoPedido(pedido.getId(), pedido.getIdCliente(),
                pedido.getIdRestaurante(), idPropietario, idEmpleado, anterior, pedido.getEstado()));
    }

    private void validarPlato(Long idPlato, Long idRestaurante) {
        Plato plato = platoPersistence.buscarPorId(idPlato).orElseThrow(() -> new PlatoNoEncontradoException(idPlato));
        if (!plato.getIdRestaurante().equals(idRestaurante)) {
            throw new DatosInvalidosException("El plato " + idPlato + " no pertenece al restaurante " + idRestaurante);
        }
        if (!plato.isActivo()) {
            throw new DatosInvalidosException("El plato " + idPlato + " no está disponible");
        }
    }

    private Long idRestauranteDelEmpleado() {
        return empleadoRestaurantePersistence.buscarIdRestaurantePorEmpleado(usuarioAutenticado.obtenerId())
                .orElseThrow(() -> new AccesoDenegadoException("El empleado no está asociado a ningún restaurante"));
    }

    private Pedido buscarPedidoDelRestauranteDelEmpleado(Long idPedido) {
        Long idRestaurante = idRestauranteDelEmpleado();
        Pedido pedido = pedidoPersistence.buscarPorId(idPedido)
                .orElseThrow(() -> new PedidoNoEncontradoException(idPedido));
        if (!pedido.getIdRestaurante().equals(idRestaurante)) {
            throw new AccesoDenegadoException("El pedido pertenece a otro restaurante");
        }
        return pedido;
    }
}
