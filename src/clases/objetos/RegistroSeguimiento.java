package objetos;
import java.time.LocalTime;
import java.util.Objects;

/**
 * RegistroSeguimiento
 */
public class RegistroSeguimiento  {
    //Atributos
    private LocalTime hora;
    private estadoPaquete historial; //Necesito un historial que incluya todo el recorrido del paquete, desde su inicio de recorrida, hasta el final //
    private Sucursal sucursal; //Se necesita incluir las sucursales por las que pasa.


    public RegistroSeguimiento(LocalTime hora, estadoPaquete historial, Sucursal sucursal){
        this.hora = Objects.requireNonNull(hora, "La hora del movimiento es obligatoria.");
        this.historial = Objects.requireNonNull(historial, "El estado del movimiento es obligatorio.");
        this.sucursal = Objects.requireNonNull(sucursal, "La sucursal del movimiento es obligatoria.");
    }

    public estadoPaquete getEstado() {
        return historial;
    }
}
