package objetos;

import java.util.LinkedList;

public abstract class Envio {
    private String codigodeSeguimiento;
    private String direccionDestinatario;
    private double costo;
    private LinkedList<paquete> paquetes;
    private LinkedList<RegistroSeguimiento> historial;
    private EtapaEnvio etapa;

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

    public void registrarMovimiento(RegistroSeguimiento movimiento) {
        if (movimiento == null) {
            throw new IllegalArgumentException("El movimiento no puede ser null.");
        }
        validarQueTienePaquetes();
        validarSiguienteMovimiento(movimiento.getEstado());
        validarEstadoActualDePaquetes(movimiento.getEstado());
        historial.add(movimiento);
    }

    public void RegistroSeguimiento(RegistroSeguimiento movimiento) {
        registrarMovimiento(movimiento);
    }

    private void validarSiguienteMovimiento(estadoPaquete nuevoEstado) {
        estadoPaquete estadoEsperado;
        if (historial.isEmpty()) {
            estadoEsperado = estadoPaquete.Recibido;
        } else {
            estadoEsperado = siguienteEstado(historial.getLast().getEstado());
        }

        if (nuevoEstado != estadoEsperado) {
            throw new IllegalStateException(
                "Movimiento incoherente: se esperaba " + estadoEsperado + " y se recibió " + nuevoEstado + "."
            );
        }
    }

    private estadoPaquete siguienteEstado(estadoPaquete estadoActual) {
        switch (estadoActual) {
            case Recibido:
                return estadoPaquete.preparacion;
            case preparacion:
                return estadoPaquete.distribucion;
            case distribucion:
                return estadoPaquete.Entregado;
            case Entregado:
                throw new IllegalStateException("No se pueden registrar movimientos después de la entrega.");
            default:
                throw new IllegalStateException("El estado " + estadoActual + " no puede registrarse como movimiento.");
        }
    }

    private void validarEstadoActualDePaquetes(estadoPaquete estadoEsperado) {
        if (!todosLosPaquetesEstanEn(estadoEsperado)) {
            throw new IllegalStateException(
                "No se puede registrar " + estadoEsperado + " porque los paquetes no están en ese estado."
            );
        }
    }

    public void mostrarHistorial() {
        for (RegistroSeguimiento movimiento : historial) {
            System.out.println(movimiento);
        }
    }

    public void resumenDeRecorrido() {
        System.out.println("Resumen de costos: " + calcularCosto());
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

    public void preparar() {
        validarQueTienePaquetes();
        if (etapa != EtapaEnvio.CREADO) {
            throw new IllegalStateException("El envío no está en la etapa de preparación.");
        }
        if (!todosLosPaquetesEstanEn(estadoPaquete.Recibido)) {
            throw new IllegalStateException("Todos los paquetes deben estar recibidos antes de prepararlos.");
        }

        for (paquete paquete : paquetes) {
            paquete.preparacion();
        }
        etapa = EtapaEnvio.PREPARADO;
    }

    void recibirEnSucursal() {
        validarQueTienePaquetes();
        if (etapa != EtapaEnvio.PREPARADO) {
            throw new IllegalStateException("El envío debe estar preparado para ser recibido en una sucursal.");
        }
        etapa = EtapaEnvio.EN_SUCURSAL;
    }

    public void inicioDeRecorrido() {
        validarQueTienePaquetes();
        if (etapa != EtapaEnvio.EN_SUCURSAL) {
            throw new IllegalStateException("El envío debe estar en una sucursal antes de iniciar su recorrido.");
        }
        if (!todosLosPaquetesEstanEn(estadoPaquete.preparacion)) {
            throw new IllegalStateException("Todos los paquetes deben estar preparados antes de distribuirse.");
        }

        for (paquete paquete : paquetes) {
            paquete.distribucion();
        }
        etapa = EtapaEnvio.EN_DISTRIBUCION;
    }

    void despacharDesdeSucursal() {
        if (etapa == EtapaEnvio.ENTREGADO) {
            throw new IllegalStateException("No se puede despachar un envío que ya fue entregado.");
        }
        if (etapa != EtapaEnvio.EN_DISTRIBUCION) {
            throw new IllegalStateException("El envío no está en distribución y no puede despacharse.");
        }
        etapa = EtapaEnvio.DESPACHADO;
    }

    public void finalizacionDelEnvio() {
        if (etapa != EtapaEnvio.DESPACHADO) {
            throw new IllegalStateException("El envío debe haber sido despachado antes de entregarse.");
        }
        if (!todosLosPaquetesEstanEn(estadoPaquete.distribucion)) {
            throw new IllegalStateException("Todos los paquetes deben estar en distribución antes de entregarse.");
        }

        for (paquete paquete : paquetes) {
            paquete.entrega();
        }
        etapa = EtapaEnvio.ENTREGADO;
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
