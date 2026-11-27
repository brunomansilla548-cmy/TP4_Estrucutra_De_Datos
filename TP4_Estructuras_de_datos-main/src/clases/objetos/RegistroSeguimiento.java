package objetos;

import java.time.LocalTime;
import java.util.Objects;

public class RegistroSeguimiento {
    private final LocalTime hora;
    private final TipoMovimiento tipo;
    private final estadoPaquete estado;
    private final Sucursal sucursal;
    private final String destino;

    private RegistroSeguimiento(LocalTime hora, TipoMovimiento tipo, estadoPaquete estado, Sucursal sucursal,String destino) {
       
        this.hora = Objects.requireNonNull(hora, "La hora del movimiento es obligatoria.");
        this.tipo = Objects.requireNonNull(tipo, "El tipo de movimiento es obligatorio.");
        this.estado = Objects.requireNonNull(estado, "El estado del paquete es obligatorio.");
        this.sucursal = sucursal;
        this.destino = destino;

        if (tipo.requiereSucursal() != (sucursal != null)
                || tipo.requiereDestino() != (destino != null)) {
            throw new IllegalArgumentException("La ubicacion no coincide con el tipo de movimiento.");
        }
        if (destino != null && destino.trim().isEmpty()) {
            throw new IllegalArgumentException("El destino de la entrega no puede estar vacio.");
        }
    }

    public static RegistroSeguimiento sinUbicacion(
            LocalTime hora,
            TipoMovimiento tipo,
            estadoPaquete estado) {
        return new RegistroSeguimiento(hora, tipo, estado, null, null);
    }

    public static RegistroSeguimiento enSucursal(
            LocalTime hora,
            TipoMovimiento tipo,
            Sucursal sucursal,
            estadoPaquete estado) {
        return new RegistroSeguimiento(
            hora,
            tipo,
            estado,
            Objects.requireNonNull(sucursal, "La sucursal del movimiento es obligatoria."),
            null
        );
    }

    public static RegistroSeguimiento enDestino(LocalTime hora, String destino) {
        return new RegistroSeguimiento(
            hora,
            TipoMovimiento.ENTREGA,
            estadoPaquete.Entregado,
            null,
            Objects.requireNonNull(destino, "El destino de la entrega es obligatorio.")
        );
    }


    public LocalTime getHora() {
        return hora;
    }

    public TipoMovimiento getTipo() {
        return tipo;
    }

    public estadoPaquete getEstado() {
        return estado;
    }

    public Sucursal getSucursal() {
        return sucursal;
    }

    public String getDestino() {
        return destino;
    }
}
