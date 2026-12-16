# DraftLink

Mando Android experimental para la fase previa a una partida de League of Legends. El móvil consulta el estado cada 1,6 segundos en primer plano. Cada acción requiere una pulsación.

## Prueba local

1. Abre League en Windows. Comprueba que tienes Node.js 24 y el comando keytool del JDK en el PATH.
2. En la carpeta del proyecto ejecuta `node --test league.test.mjs`.
3. Busca la IPv4 privada del adaptador activo con `ipconfig`. Ejecuta `node bridge.mjs 192.168.1.25` sustituyendo la IP de ejemplo por la del PC. Si la instalación está en otra ruta, configura LEAGUE_LOCKFILE con la ruta completa del archivo lockfile antes de arrancar.
4. Abre DraftLink en Android 8 o posterior en la misma red privada. Pega la línea de sesión desde la IP hasta el final de la clave. Mantén el código privado y evita abrir el puerto 8787 a Internet.
5. Comprueba que la fase coincide con la del PC antes de enviar acciones. Para cerrar la sesión detén el servidor con Ctrl+C. Al reiniciarlo se genera otro código.

Para compilar desde el código fuente, abre la carpeta raíz en Android Studio con SDK 36, plugin Android 9.1.1 y Gradle 9.3.1 instalado. El repositorio no incluye el wrapper.

## Alcance

- Sala, modo, preferencias de posición, invitación por ID numérico de invocador y cola.
- Aceptar o rechazar, preseleccionar, vetar, elegir e intercambiar posición u orden.
- Hechizos y activación de páginas de runas existentes. Se necesitan los ID del cliente. Faltan los selectores por nombre y la edición individual de runas.
- Las pruebas usan respuestas simuladas. Falta validar la integración en dispositivo y con el cliente real. La interfaz local del cliente puede cambiar.

Proyecto independiente sin afiliación con Riot Games.
