package objetos;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;

public enum TipoMovimiento {
    RECEPCION_PAQUETE(false, false),
    PREPARACION_ENVIO(false, false),
    RECEPCION_EN_SUCURSAL(true, false),
    INICIO_DISTRIBUCION(true, false),
    DESPACHO_DESDE_SUCURSAL(true, false),
    ENTREGA(false, true);

    private static final Map<TipoMovimiento, EnumSet<TipoMovimiento>> SIGUIENTES = crearTransiciones();

    private final boolean requiereSucursal;
    private final boolean requiereDestino;

    TipoMovimiento(boolean requiereSucursal, boolean requiereDestino) {
        this.requiereSucursal = requiereSucursal;
        this.requiereDestino = requiereDestino;
    }

    private static Map<TipoMovimiento, EnumSet<TipoMovimiento>> crearTransiciones() {
        Map<TipoMovimiento, EnumSet<TipoMovimiento>> transiciones =
            new EnumMap<>(TipoMovimiento.class);
        transiciones.put(RECEPCION_PAQUETE, EnumSet.of(PREPARACION_ENVIO));
        transiciones.put(PREPARACION_ENVIO, EnumSet.of(RECEPCION_EN_SUCURSAL));
        transiciones.put(RECEPCION_EN_SUCURSAL, EnumSet.of(INICIO_DISTRIBUCION));
        transiciones.put(INICIO_DISTRIBUCION, EnumSet.of(DESPACHO_DESDE_SUCURSAL));
        transiciones.put(
            DESPACHO_DESDE_SUCURSAL,
            EnumSet.of(RECEPCION_EN_SUCURSAL, ENTREGA)
        );
        return transiciones;
    }

    boolean requiereSucursal() {
        return requiereSucursal;
    }

    boolean requiereDestino() {
        return requiereDestino;
    }

    boolean puedeSeguirA(TipoMovimiento siguiente) {
        EnumSet<TipoMovimiento> permitidos = SIGUIENTES.get(this);
        return permitidos != null && permitidos.contains(siguiente);
    }
}
