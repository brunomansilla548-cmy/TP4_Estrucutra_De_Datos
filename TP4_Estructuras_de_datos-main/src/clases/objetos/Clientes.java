package objetos;

import java.util.LinkedList;


public class Clientes {

    //Creo los atributos de clientes 
    private String nombre;
    private int dni;
    private String formaDePago;
    private String Direccion; 
    private LinkedList <Envio> envios; //lista enlazada hago referencia a la clase existente


    public Clientes (String nombre, int dni, String formaDePago, String Direccion) {
        this.nombre = nombre;
        this.dni = dni;
        this.formaDePago = formaDePago;
        this.Direccion = Direccion; 
        this.envios= new LinkedList<>();
    };

    public int getDni() {
        return dni;
    }


    //Se guarda cada envio realizado por el cliente en la lista creada. 
    public void agregarEnvio( Envio envio) {
        if (envio == null) {
            throw new IllegalArgumentException("El envío no puede ser null.");
        }
        envio.validarRegistro();
        envios.add(envio);
    }

    public String  pagoDeEnvio(){          
       return this.formaDePago = "Credito" + "Debito" + "Prepaga";
    }
    
    

};








