
import java.time.LocalTime;//El registro de seguimiento necesita la hora en la que se realizo el envnio
import java.util.List;
import objetos.Envio;
import objetos.paquete;
import objetos.Clientes;
import objetos.RegistroSeguimiento;
import objetos.RegistroCentral;
import objetos.Sucursal;
import objetos.estadoPaquete;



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

        paquete1.recepcion();
        paquete2.recepcion();
        envioRegistrado.registrarMovimiento(
            new RegistroSeguimiento(LocalTime.now(), estadoPaquete.Recibido, sucursal1)
        );
        envioRegistrado.preparar();
        envioRegistrado.registrarMovimiento(
            new RegistroSeguimiento(LocalTime.now(), estadoPaquete.preparacion, sucursal1)
        );

        //Empieza el recorrido desde una sucursal
        sucursal1.recibirEnvio(envioRegistrado); // Utilizo metodos de la clase Sucursal para recibir el envio.
        envioRegistrado.inicioDeRecorrido();
        envioRegistrado.registrarMovimiento(
            new RegistroSeguimiento(LocalTime.now(), estadoPaquete.distribucion, sucursal1)
        );
        List<Envio> enviosDespachados = sucursal1.despachar(1);
        if (enviosDespachados.isEmpty()) {
            System.out.println("No hay envíos pendientes de despacho.");
        } else {
            for (Envio envio : enviosDespachados) {
                envio.finalizacionDelEnvio();
                envio.registrarMovimiento(
                    new RegistroSeguimiento(LocalTime.now(), estadoPaquete.Entregado, sucursal1)
                );
            }
        }

        //-----------------------------------------------------------------------------------------------------------------------------------------

        //Se muestra los costos totales del envio.
        envioRegistrado.resumenDeRecorrido();
        envioRegistrado.mostrarHistorial(); //Se muestra el historial de seguimiento del paquete.

    //--------------------------------------------------------------------------------------------------------------------------------------
    
   
    }
}
