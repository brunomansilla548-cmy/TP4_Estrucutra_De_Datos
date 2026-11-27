package objetos;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public abstract class Envio {
    private String codigodeSeguimiento;
    private String direccionDestinatario;
    private double costo;
    private LinkedList<paquete> paquetes;
    private LinkedList<RegistroSeguimiento> historial;
    private EtapaEnvio etapa;
    private Sucursal sucursalActual;

    private enum EtapaEnvio {
        CREADO,
        PREPARADO,
        EN_SUCURSAL,
        EN_DISTRIBUCION,
        DESPACHADO,
        ENTREGADO
    }

    public Envio(String codigodeSeguimiento, String direccionDestinatario, double costo) {
        this.codigodeSeguimiento = codigodeSeguimiento;
        this.direccionDestinatario = direccionDestinatario;
        this.costo = costo;
        this.paquetes = new LinkedList<>();
        this.historial = new LinkedList<>();
        this.etapa = EtapaEnvio.CREADO;
    }

    public String getCodigoSeguimiento() {
        return codigodeSeguimiento;
    }

    public List<RegistroSeguimiento> getHistorial() {
        return Collections.unmodifiableList(new ArrayList<>(historial));
    }

    public List<Sucursal> getSucursalesRecorridas() {
        List<Sucursal> sucursales = new ArrayList<>();
        for (RegistroSeguimiento movimiento : historial) {
            if (movimiento.getTipo() == TipoMovimiento.RECEPCION_EN_SUCURSAL) {
                sucursales.add(movimiento.getSucursal());
            }
        }
        return Collections.unmodifiableList(sucursales);
    }

    public Optional<RegistroSeguimiento> getUltimoMovimiento() {
        return Optional.ofNullable(historial.peekLast());
    }

    private void validarMovimiento(RegistroSeguimiento movimiento) {
        if (movimiento == null) {
            throw new IllegalArgumentException("El movimiento no puede ser null.");
        }
        validarQueTienePaquetes();
        validarSiguienteMovimiento(movimiento.getTipo());
        validarEstadoActualDePaquetes(movimiento.getEstado());
    }

    private void validarSiguienteMovimiento(TipoMovimiento nuevoMovimiento) {
        if (historial.isEmpty()) {
            if (nuevoMovimiento != TipoMovimiento.RECEPCION_PAQUETE) {
                throw new IllegalStateException(
                    "El primer movimiento debe ser " + TipoMovimiento.RECEPCION_PAQUETE + "."
                );
            }
            return;
        }

        TipoMovimiento ultimoMovimiento = historial.getLast().getTipo();
        if (!ultimoMovimiento.puedeSeguirA(nuevoMovimiento)) {
            if (ultimoMovimiento == TipoMovimiento.ENTREGA) {
                throw new IllegalStateException("No se pueden registrar movimientos después de la entrega.");
            }
            throw new IllegalStateException(
                "Movimiento incoherente: " + nuevoMovimiento
                    + " no puede seguir a " + ultimoMovimiento + "."
            );
        }
    }

    private void validarEstadoActualDePaquetes(estadoPaquete estadoEsperado) {
        if (!todosLosPaquetesEstanEn(estadoEsperado)) {
            throw new IllegalStateException(
                "No se puede registrar " + estadoEsperado + " porque los paquetes no están en ese estado."
            );
        }
    }

    public double resumenDeRecorrido() {
        return calcularCosto();
    }

    public void agregarPaquete(paquete nuevoPaquete) {
        if (nuevoPaquete == null) {
            throw new IllegalArgumentException("El paquete no puede ser null.");
        }
        if (!todaviaNoSalio()) {
            throw new IllegalStateException("No se pueden agregar paquetes después de iniciar el envío.");
        }
        if (!hayLugar()) {
            throw new IllegalStateException("El envío admite un máximo de tres paquetes.");
        }
        paquetes.add(nuevoPaquete);
    }

    public void recibirPaquetes() {
        validarQueTienePaquetes();
        if (etapa != EtapaEnvio.CREADO) {
            throw new IllegalStateException("El envío ya inició y no puede recibir paquetes.");
        }
        if (!todosLosPaquetesEstanEn(estadoPaquete.Creado)) {
            throw new IllegalStateException("Todos los paquetes deben estar creados antes de recibirse.");
        }

        RegistroSeguimiento movimiento = RegistroSeguimiento.sinUbicacion(
            LocalTime.now(),
            TipoMovimiento.RECEPCION_PAQUETE,
            estadoPaquete.Recibido
        );
        validarSiguienteMovimiento(movimiento.getTipo());
        for (paquete paquete : paquetes) {
            paquete.recepcion();
        }
        historial.add(movimiento);
    }

    public void preparar() {
        validarQueTienePaquetes();
        if (etapa != EtapaEnvio.CREADO) {
            throw new IllegalStateException("El envío no está en la etapa de preparación.");
        }
        if (!todosLosPaquetesEstanEn(estadoPaquete.Recibido)) {
            throw new IllegalStateException("Todos los paquetes deben estar recibidos antes de prepararlos.");
        }

        RegistroSeguimiento movimiento = RegistroSeguimiento.sinUbicacion(
            LocalTime.now(),
            TipoMovimiento.PREPARACION_ENVIO,
            estadoPaquete.preparacion
        );
        validarSiguienteMovimiento(movimiento.getTipo());
        for (paquete paquete : paquetes) {
            paquete.preparacion();
        }
        etapa = EtapaEnvio.PREPARADO;
        historial.add(movimiento);
    }

    void recibirEnSucursal(Sucursal sucursal) {
        Objects.requireNonNull(sucursal, "La sucursal no puede ser null.");
        validarQueTienePaquetes();
        if (etapa != EtapaEnvio.PREPARADO && etapa != EtapaEnvio.DESPACHADO) {
            throw new IllegalStateException(
                "El envío debe estar preparado o despachado para ser recibido en una sucursal."
            );
        }

        estadoPaquete estadoActual = etapa == EtapaEnvio.PREPARADO
            ? estadoPaquete.preparacion
            : estadoPaquete.distribucion;
        validarEstadoActualDePaquetes(estadoActual);
        RegistroSeguimiento movimiento = RegistroSeguimiento.enSucursal(
            LocalTime.now(),
            TipoMovimiento.RECEPCION_EN_SUCURSAL,
            sucursal,
            estadoActual
        );
        validarMovimiento(movimiento);
        historial.add(movimiento);
        sucursalActual = sucursal;
        etapa = EtapaEnvio.EN_SUCURSAL;
    }

    public void inicioDeRecorrido() {
        validarQueTienePaquetes();
        if (etapa != EtapaEnvio.EN_SUCURSAL) {
            throw new IllegalStateException("El envío debe estar en una sucursal antes de iniciar su recorrido.");
        }
        boolean paquetesPreparados = todosLosPaquetesEstanEn(estadoPaquete.preparacion);
        boolean paquetesEnDistribucion = todosLosPaquetesEstanEn(estadoPaquete.distribucion);
        if (!paquetesPreparados && !paquetesEnDistribucion) {
            throw new IllegalStateException(
                "Todos los paquetes deben estar preparados o ya en distribución."
            );
        }
        if (sucursalActual == null) {
            throw new IllegalStateException("El envío no tiene una sucursal actual.");
        }

        RegistroSeguimiento movimiento = RegistroSeguimiento.enSucursal(
            LocalTime.now(),
            TipoMovimiento.INICIO_DISTRIBUCION,
            sucursalActual,
            estadoPaquete.distribucion
        );
        validarSiguienteMovimiento(movimiento.getTipo());

        if (paquetesPreparados) {
            for (paquete paquete : paquetes) {
                paquete.distribucion();
            }
        }
        etapa = EtapaEnvio.EN_DISTRIBUCION;
        historial.add(movimiento);
    }

    void validarDespachoDesdeSucursal(Sucursal sucursal) {
        Objects.requireNonNull(sucursal, "La sucursal no puede ser null.");
        if (etapa == EtapaEnvio.ENTREGADO) {
            throw new IllegalStateException("No se puede despachar un envío que ya fue entregado.");
        }
        if (etapa != EtapaEnvio.EN_DISTRIBUCION) {
            throw new IllegalStateException("El envío no está en distribución y no puede despacharse.");
        }
        if (sucursalActual != sucursal) {
            throw new IllegalStateException("El envío no está en esta sucursal.");
        }
        validarQueTienePaquetes();
        validarEstadoActualDePaquetes(estadoPaquete.distribucion);
        validarSiguienteMovimiento(TipoMovimiento.DESPACHO_DESDE_SUCURSAL);
    }

    void despacharDesdeSucursal(Sucursal sucursal) {
        validarDespachoDesdeSucursal(sucursal);
        RegistroSeguimiento movimiento = RegistroSeguimiento.enSucursal(
            LocalTime.now(),
            TipoMovimiento.DESPACHO_DESDE_SUCURSAL,
            sucursal,
            estadoPaquete.distribucion
        );
        validarMovimiento(movimiento);
        historial.add(movimiento);
        etapa = EtapaEnvio.DESPACHADO;
        sucursalActual = null;
    }

    public void finalizacionDelEnvio() {
        if (etapa != EtapaEnvio.DESPACHADO) {
            throw new IllegalStateException("El envío debe haber sido despachado antes de entregarse.");
        }
        if (!todosLosPaquetesEstanEn(estadoPaquete.distribucion)) {
            throw new IllegalStateException("Todos los paquetes deben estar en distribución antes de entregarse.");
        }

        RegistroSeguimiento movimiento = RegistroSeguimiento.enDestino(
            LocalTime.now(),
            direccionDestinatario
        );
        validarSiguienteMovimiento(movimiento.getTipo());
        for (paquete paquete : paquetes) {
            paquete.entrega();
        }
        etapa = EtapaEnvio.ENTREGADO;
        historial.add(movimiento);
    }

    boolean estaEntregado() {
        return etapa == EtapaEnvio.ENTREGADO;
    }

    boolean estaEnDistribucion() {
        return etapa == EtapaEnvio.EN_DISTRIBUCION;
    }

    void validarRegistro() {
        validarQueTienePaquetes();
        if (!todaviaNoSalio()) {
            throw new IllegalStateException("El envío ya inició y no se puede registrar nuevamente.");
        }
    }

    private void validarQueTienePaquetes() {
        if (!tienePaquetes()) {
            throw new IllegalStateException("No se puede operar ni registrar un envío sin paquetes.");
        }
    }

    private boolean tienePaquetes() {
        return !paquetes.isEmpty();
    }

    private boolean hayLugar() {
        return paquetes.size() < 3;
    }

    private boolean todaviaNoSalio() {
        return etapa == EtapaEnvio.CREADO && historial.isEmpty();
    }

    private boolean todosLosPaquetesEstanEn(estadoPaquete estadoEsperado) {
        for (paquete paquete : paquetes) {
            if (paquete.getEstado() != estadoEsperado) {
                return false;
            }
        }
        return true;
    }

    public abstract double calcularCosto();

    public abstract double aplicarRecargo();
}
