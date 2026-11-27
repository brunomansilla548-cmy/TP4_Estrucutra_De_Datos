package objetos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.NoSuchElementException;

public class RegistroCentral {
    private final ArrayList<Clientes> clientes;
    private final HashMap<String, Sucursal> sucursales;
    private final HashMap<String, Envio> envios;

    public RegistroCentral() {
        this.clientes = new ArrayList<>();
        this.sucursales = new HashMap<>();
        this.envios = new HashMap<>();
    }

    public void registrarCliente(Clientes cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser null.");
        }
        if (buscarClientePorDni(cliente.getDni()) != null) {
            throw new IllegalArgumentException("Ya existe un cliente con DNI " + cliente.getDni() + ".");
        }
        clientes.add(cliente);
    }

    public List<Clientes> listarClientes() {
        return Collections.unmodifiableList(new ArrayList<>(clientes));
    }

    public Clientes buscarClienteSecuencial(int dni) {
        Clientes cliente = buscarClientePorDni(dni);
        if (cliente == null) {
            throw new NoSuchElementException("No existe un cliente con DNI " + dni + ".");
        }
        return cliente;
    }

    public void registrarSucursal(Sucursal sucursal) {
        if (sucursal == null) {
            throw new IllegalArgumentException("La sucursal no puede ser null.");
        }

        String nombre = sucursal.getNombre();
        validarClave(nombre, "El nombre de sucursal");
        if (sucursales.containsKey(nombre)) {
            throw new IllegalArgumentException("Ya existe una sucursal con nombre " + nombre + ".");
        }
        sucursales.put(nombre, sucursal);
    }

    public void registrarEnvio(Envio envio) {
        if (envio == null) {
            throw new IllegalArgumentException("El envío no puede ser null.");
        }

        String codigo = envio.getCodigoSeguimiento();
        validarClave(codigo, "El código de seguimiento");
        if (envios.containsKey(codigo)) {
            throw new IllegalArgumentException("Ya existe un envío con código " + codigo + ".");
        }
        envios.put(codigo, envio);
    }

    public Envio buscarEnvio(String codigo) {
        validarClave(codigo, "El código de seguimiento");
        Envio envio = envios.get(codigo);
        if (envio == null) {
            throw new NoSuchElementException("No existe un envío con código " + codigo + ".");
        }
        return envio;
    }

    private Clientes buscarClientePorDni(int dni) {
        for (Clientes cliente : clientes) {
            if (cliente.getDni() == dni) {
                return cliente;
            }
        }
        return null;
    }

    private void validarClave(String clave, String descripcion) {
        if (clave == null || clave.trim().isEmpty()) {
            throw new IllegalArgumentException(descripcion + " no puede estar vacío.");
        }
    }
}
