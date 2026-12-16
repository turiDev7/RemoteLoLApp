# Revisión visual de vinculación

Veredicto · La pantalla tiene identidad propia, con demasiada igualdad visual entre acciones.

Revisado · Pantalla de vinculación de RiftBeacon Dev en un móvil Android físico, mediante captura ADB. Puntuación anterior de código para el conjunto de vinculación y sala · 15/24. La pantalla de vinculación se revisó visualmente sin recalcular la puntuación del conjunto.

## Observaciones visuales

- El botón QR destaca mediante borde turquesa. Los botones de reconexión, demo y actualizaciones tienen tamaño y tratamiento similares a los de conectar por PIN (`MainActivity.java:146`, `:199`–`:225`). Conviene agrupar las acciones secundarias y reducir su peso visual.
- Las instrucciones y el título usan una tipografía serif gruesa y de tamaño visual parecido al de los botones (`MainActivity.java:135`, `:149`). Reservar la mayor intensidad para el título y las acciones principales facilitaría el escaneo.
- La cabecera muestra «DRAFTLINK / 04» (`MainActivity.java:96`), mientras la aplicación se presenta como RiftBeacon. Confirmar si el nombre y el número son parte de la identidad deseada.
- El fondo ilustrado azul y dorado funciona como identidad distintiva. La entrada PIN y el botón QR se reconocen visualmente.

## Límites

- ADB permite capturas, pero el dispositivo rechazó la inyección de pulsaciones por falta de `INJECT_EVENTS`. No se cambió la configuración del teléfono.
- No se pudieron revisar el selector de juego, la sala, el texto ampliado ni TalkBack en ejecución. Performance · sin perfilar.
- No se modificó la interfaz. Para revisar las demás pantallas hace falta abrirlas manualmente en el teléfono.
