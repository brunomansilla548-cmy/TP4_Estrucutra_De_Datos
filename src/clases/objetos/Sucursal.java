package objetos;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
//Necesito importar la clase paquete para usar los metodos encaplusados en el enum estado paquete.
public class Sucursal  {
    //Caracteristicas que agregue de sucursal
    private String direccion;
    private String nombre;
    private Queue<Envio> envios;
   

    //Constructor 
    public Sucursal (String direccion, String nombre){
     
        this.direccion = direccion;
        this.nombre = nombre;
        this.envios = new LinkedList<>();
        

    }

    public String getNombre() {
        return nombre;
    }

    //Metodos 
    // Cada sucursal recibie muchos envios, y un envio puede pasar por muchas sucursales, por eso es necesario una lista con los envios recibidos.
    public void recibirEnvio(Envio envio){
        validarEnvio(envio);
        if (yaContieneEnvio(envio)) {
            throw new IllegalStateException("El envío ya se encuentra en esta sucursal.");
        }
        envio.recibirEnSucursal();
        envios.add(envio);
    }

    public List<Envio> despachar(int cantidad) {
        if (cantidad < 0) {
            throw new IllegalArgumentException("La cantidad a despachar no puede ser negativa.");
        }
        if (cantidad == 0 || envios.isEmpty()) {
            return new ArrayList<>();
        }

        int cantidadADespachar = Math.min(cantidad, envios.size());
        validarEnviosDespachables(cantidadADespachar);

        List<Envio> despachados = new ArrayList<>(cantidadADespachar);
        for (int i = 0; i < cantidadADespachar; i++) {
            Envio envio = envios.peek();
            envio.despacharDesdeSucursal();
            despachados.add(envios.remove());
        }
        return despachados;
    }

    private void validarEnvio(Envio envio) {
        if (envio == null) {
            throw new IllegalArgumentException("El envío no puede ser null.");
        }
    }

    private boolean yaContieneEnvio(Envio envio) {
        return envios.contains(envio);
    }

    private void validarEnviosDespachables(int cantidad) {
        Iterator<Envio> iterador = envios.iterator();
        for (int i = 0; i < cantidad; i++) {
            Envio envio = iterador.next();
            if (envio.estaEntregado()) {
                throw new IllegalStateException("No se puede despachar un envío que ya fue entregado.");
            }
            if (!envio.estaEnDistribucion()) {
                throw new IllegalStateException("El envío debe estar en distribución para ser despachado.");
            }
        }
    }
    
    
}
