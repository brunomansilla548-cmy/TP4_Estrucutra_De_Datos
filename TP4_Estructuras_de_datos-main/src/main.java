
import java.util.ArrayList;
import java.util.List;
import objetos.Envio;
import objetos.paquete;
import objetos.Clientes;
import objetos.RegistroSeguimiento;
import objetos.RegistroCentral;
import objetos.Sucursal;



public class main {

    public static void main(String[] args) {

        //Coloco los datos correspondientes

        //Declaracion de clases  
        Clientes cliente1 = new Clientes("Julian", 20356795, "Credito", "Av. Mitre");

        Sucursal sucursal1 = new Sucursal("General Paz 145", "Pedidos SRL");
        
        paquete paquete1 = new paquete(1,"Notebook",40,2.5);

        paquete paquete2 = new paquete(2, "Celular", 20, 0.5);

        Envio envio1 = new envioEstandar("ABC123", "Av. Nueve de Julio 742", 5000); 

        RegistroCentral registroCentral = new RegistroCentral();
        registroCentral.registrarCliente(cliente1);
        registroCentral.registrarSucursal(sucursal1);
        registroCentral.registrarEnvio(envio1);

        Clientes clienteRegistrado = registroCentral.buscarClienteSecuencial(cliente1.getDni());
        Envio envioRegistrado = registroCentral.buscarEnvio(envio1.getCodigoSeguimiento());

        //----------------------------------------------------------------------------------------------------------------------------------

        //Utilizo metodos de envio para agregar paquetes. 
        envioRegistrado.agregarPaquete(paquete1);
        envioRegistrado.agregarPaquete(paquete2);

        //Se guarda el envio en la lista de clientes, para que el cliente pueda tener un historial de envios realizados.
        clienteRegistrado.agregarEnvio(envioRegistrado);

        envioRegistrado.recibirPaquetes();
        envioRegistrado.preparar();

        //Empieza el recorrido desde una sucursal
        sucursal1.recibirEnvio(envioRegistrado); // Utilizo metodos de la clase Sucursal para recibir el envio.
        envioRegistrado.inicioDeRecorrido();
        List<Envio> enviosDespachados = sucursal1.despachar(1);
        if (enviosDespachados.isEmpty()) {
            System.out.println("No hay envíos pendientes de despacho.");
        } else {
            for (Envio envio : enviosDespachados) {
                envio.finalizacionDelEnvio();
            }
        }

        //-----------------------------------------------------------------------------------------------------------------------------------------

        System.out.println("Resumen de costos: " + envioRegistrado.resumenDeRecorrido());

        List<String> nombresSucursales = new ArrayList<>();
        for (Sucursal sucursal : envioRegistrado.getSucursalesRecorridas()) {
            nombresSucursales.add(sucursal.getNombre());
        }
        System.out.println("Sucursales recorridas: " + String.join(" -> ", nombresSucursales));

        for (RegistroSeguimiento movimiento : envioRegistrado.getHistorial()) {
            String ubicacion = movimiento.getSucursal() != null
                ? movimiento.getSucursal().getNombre()
                : movimiento.getDestino();
            if (ubicacion == null) {
                ubicacion = "-";
            }
            System.out.println(
                movimiento.getHora() + " - " + movimiento.getTipo()
                    + " - " + movimiento.getEstado() + " - " + ubicacion
            );
        }

    //--------------------------------------------------------------------------------------------------------------------------------------
    
   
    }
}
