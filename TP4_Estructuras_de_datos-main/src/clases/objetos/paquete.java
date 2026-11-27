package objetos;


public class paquete {
    //Declaro los atributos necesarios
    private int codigodePaquete;
    private String descripcionGeneral; 
    private double dimensiones;
    private double peso; 
    private estadoPaquete estado;

    public paquete (int codigodePaquete, String descripcionGeneral, double dimensiones, double peso ){
        this.codigodePaquete = codigodePaquete;
        this.descripcionGeneral = descripcionGeneral;
        this.dimensiones = dimensiones;
        this.peso = peso; 
        this.estado = estadoPaquete.Creado;
    }

    public void recepcion(){
        if (estado != estadoPaquete.Creado) {
            throw new IllegalStateException(
                "No se puede recibir el paquete desde el estado " + estado + "."
            );
        }
        estado = estadoPaquete.Recibido;
    }

    public void preparacion(){
        if (estado != estadoPaquete.Recibido) {
            throw new IllegalStateException(
                "No se puede preparar el paquete desde el estado " + estado + "."
            );
        }
        estado = estadoPaquete.preparacion;
    }

    public void distribucion(){
        if (estado != estadoPaquete.preparacion) {
            throw new IllegalStateException(
                "No se puede enviar a distribución el paquete desde el estado " + estado + "."
            );
        }
        estado = estadoPaquete.distribucion;
    }

    public void entrega(){
        if (estado != estadoPaquete.distribucion) {
            throw new IllegalStateException(
                "No se puede entregar el paquete desde el estado " + estado + "."
            );
        }
        estado = estadoPaquete.Entregado;
    }

    public estadoPaquete getEstado() {
        return estado;
    }
}
