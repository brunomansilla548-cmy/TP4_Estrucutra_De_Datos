
## Parte 1: identificadores y excepciones

- Los codigos de seguimiento de `Envio` se mantienen como `String`, porque pueden ser alfanumericos (por ejemplo, `ABC123`). La Parte 2 usa `HashMap<String, Envio>` para conservarlos sin conversiones ni perdida de informacion.
- El DNI de `Clientes` cambie el double por int, porque es un identificador y no un valor para calculos. Se utilizo `getDni()` para permitir su consulta.
- En sucursal uso el nomrbe ocmo clave se agrego `getNombre()`. El registro rechaza nombres duplicados para evitar ambiguedades.
- Se agrego `getCodigoSeguimiento()` a `Envio`. Los getters permiten consultar identificadores sin modificar los objetos guardados, el registro conservara referencias a los mismos objetos y no copias.
- Se utilizo `IllegalArgumentException` para datos nulos o claves duplicadas, `NoSuchElementException` cuando una busqueda no encuentra el elemento y `IllegalStateException` para operaciones incompatibles con el estado del objeto.


## Parte 2: registro y busqueda de envios

- Se creo `RegistroCentral`, que guarda clientes en `ArrayList<Clientes>`, sucursales en `HashMap<String, Sucursal>` identificadas por nombre y envios en `HashMap<String, Envio>` identificados por codigo de seguimiento.
- `registrarCliente`, `registrarSucursal` y `registrarEnvio` rechazan objetos nulos y claves duplicadas con `IllegalArgumentException`.
- `listarClientes` devuelve una vista no modificable de una copia de la lista; los elementos siguen siendo los mismos objetos registrados.
- `buscarEnvio(String codigo)` devuelve el envio registrado o lanza `NoSuchElementException` si no existe.
- El registro no imprime, modifica ni ejecuta acciones de negocio sobre los objetos. `main` recupera el envio y las acciones siguen delegadas a `Envio` y `Sucursal`.
- La instancia de `RegistroCentral` se crea una sola vez en `main`.

## Parte 3: cola de despacho

- `Sucursal` mantiene los envios pendientes en una `Queue<Envio>`, `recibirEnvio(Envio)` agrega cada envio al final y conserva sus validaciones de etapa y duplicado.
- `despachar(int cantidad)` retira hasta la cantidad solicitada en orden FIFO y devuelve la lista de envios despachados. Si hay menos pendientes que la cantidad, despacha los que haya.
- Si no hay envios pendientes, o se solicita despachar cero, devuelve una lista vacia sin lanzar excepciones ni imprimir. `main` informa ese resultado al usuario.
- Una cantidad negativa se rechaza con `IllegalArgumentException`. Antes de modificar la cola, se verifica que todos los envios del lote esten en distribucion; asi un lote invalido no pierde envios ni despacha parcialmente.
- La sucursal delega en `Envio` las transiciones y el registro automatico de recepcion y despacho, incluyendo la sucursal donde ocurre cada evento.

## Criterio acordado para el historial del recorrido

- La etapa interna de `Envio`, el estado de cada paquete y el historial de movimientos representan conceptos distintos: la etapa controla que operaciones se permiten, el estado describe la condicion del paquete y el historial registra eventos cronologicos.
- Los movimientos tienen una categoria propia, separada de `estadoPaquete`: `RECEPCION_PAQUETE`, `PREPARACION_ENVIO`, `RECEPCION_EN_SUCURSAL`, `INICIO_DISTRIBUCION`, `DESPACHO_DESDE_SUCURSAL` y `ENTREGA`.
- La recepcion inicial y la preparacion corresponden a los cambios de estado `Recibido` y `preparacion`, respectivamente. El inicio de distribucion cambia el estado del paquete a `distribucion`, y la entrega lo cambia a `Entregado`.
- La recepcion en sucursal y el despacho desde sucursal son eventos logisticos: por si mismos no cambian el estado del paquete. Cada uno debe identificar la sucursal donde ocurre, y puede repetirse en sucursales distintas a lo largo del recorrido.
- La entrega ocurre en el destino, no necesariamente en una sucursal. Su registro debe identificar el destino o la ubicacion de entrega, sin atribuirla artificialmente a una sucursal.
- La recepcion y el despacho en sucursal se registran automaticamente al ejecutar esas operaciones. La recepcion inicial, preparacion, inicio de distribucion y entrega siguen registrandose explicitamente hasta integrar sus eventos con esas operaciones.
- `Envio` expone el historial, el ultimo movimiento y las sucursales visitadas mediante consultas de solo lectura. Las sucursales se devuelven en orden de llegada y las visitas repetidas se conservan; la impresion queda a cargo de `main`.

## Parte 4.a: busqueda secuencial de clientes

- `RegistroCentral.buscarClienteSecuencial(int dni)` recorre la lista de clientes desde el inicio hasta encontrar el DNI solicitado.
- Si encuentra el cliente, devuelve la misma instancia registrada. Si no existe, lanza `NoSuchElementException`.

## Parte 5: integracion y verificacion

- `main` crea una instancia de `RegistroCentral`, registra el cliente, la sucursal y el envio, y luego busca al cliente por DNI y al envio por codigo antes de operar con ellos.
- El envio recuperado del registro es la misma instancia registrada, el flujo mantiene las responsabilidades de negocio en `Envio` y `Sucursal`, e incluye el despacho a traves de la cola.
- Se verificaron registros duplicados de clientes y envios, busquedas de DNI y codigo inexistentes, identidad de los objetos recuperados, orden FIFO, despacho limitado por cantidad y cola vacia.

