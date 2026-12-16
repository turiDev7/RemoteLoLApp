# RemoteQueue

Controla la sala y la selección de campeones o agentes de **League of Legends** y **VALORANT** desde Android. RemoteQueue conecta el móvil con el cliente del PC mediante un puente local de Windows.

[Read in English](README.md)

Consulta [Seguridad](SECURITY.md) para conocer las medidas de vinculación, actualización y revisión antivirus.

La aplicación está diseñada para la fase previa a la partida. El cliente de League sigue ejecutándose en el PC y determina qué acciones están disponibles.

**Versión 0.8.2** · Android 8 o posterior · Windows x64

## Interfaz

| Windows · Vinculación | Android · Sala de demostración |
| --- | --- |
| ![Ventana de vinculación de Windows](docs/screenshots/windows.png) | <img src="docs/screenshots/android-lobby.png" width="270" alt="Sala de Android en modo demo"> |

| Android · Confirmación | Android · Selección |
| --- | --- |
| <img src="docs/screenshots/android-ready.png" width="270" alt="Confirmación de partida en Android"> | <img src="docs/screenshots/android-draft.png" width="270" alt="Selección de campeones en Android"> |

Las capturas de Android proceden de la demo instalada en un emulador. La ventana de Windows se renderizó con un QR y un PIN ficticios. No se muestran credenciales de una sesión real.

## Qué puedes hacer

- **Salas y colas** — Crear o abandonar salas, elegir modo y posiciones, buscar o cancelar partidas y aceptar o rechazar la confirmación.
- **Amigos** — Invitar desde carpetas expandibles que reflejan la organización del cliente. Los desconectados aparecen en un grupo separado. También puedes responder a invitaciones recibidas.
- **Selección** — Buscar campeones por nombre, preseleccionar, vetar y fijar cuando corresponda a tu turno. Consultar aliados e intercambiar posiciones u orden si League lo permite.
- **Configuración** — Cambiar hechizos, editar páginas de runas y elegir aspectos disponibles del campeón fijado.
- **Chat** — Leer y enviar mensajes de selección. El historial se actualiza automáticamente mientras el chat está abierto.
- **Avisos** — Recibir notificaciones de partida encontrada en segundo plano, responder desde la notificación y silenciar el sonido desde la pantalla de modos. El sonido incluido es una señal original inspirada en League.
- **Idioma** — Pulsa la bandera en Android para cambiar entre español e inglés. La preferencia se guarda.
- **Actualizaciones** — Consultar las releases de GitHub desde Android o Windows. La instalación requiere confirmación cuando corresponde.

Los modos y acciones disponibles dependen del cliente, la región y la fase de la sesión.

## Cómo conectar

1. Descarga los paquetes de la sección [Releases](https://github.com/turiDev7/RemoteLoLApp/releases) si hay una versión publicada. También puedes compilar el proyecto siguiendo las instrucciones de desarrollo.
2. Extrae **todo** `DraftLink-Windows.zip` y ejecuta `DraftLink.exe` desde la carpeta portable. Abre League en el PC.
3. Haz doble clic en el icono de la bandeja de Windows para ver el QR y el PIN.
4. Abre la app Android y escanea el QR o introduce el PIN de ocho cifras. Ambos dispositivos deben estar en la misma red privada.
5. Cierra la ventana de Windows para dejar el puente en la bandeja. Android mostrará la fase del cliente y reconectará cuando sea posible.

Si falla el PIN, prueba el QR y comprueba la red privada y el firewall. Los códigos caducan. Generar códigos nuevos invalida la vinculación anterior. No abras puertos en el router ni compartas códigos activos.

Para una instalación de League personalizada, configura `LEAGUE_LOCKFILE` con la ruta del lockfile. No publiques ese archivo ni sus credenciales.

## VALORANT

Con VALORANT abierto y la sesión iniciada en Riot Client, elige VALORANT en Android después de vincular el PC. Puedes invitar amigos, elegir una cola disponible, iniciar o cancelar la búsqueda y preseleccionar o fijar manualmente un agente. La selección de los aliados se actualiza mientras la pantalla está abierta.

La colección muestra aspectos disponibles según los datos de propiedad del cliente, con imágenes del catálogo público. Puedes cambiar el aspecto equipado desde la sala o durante la búsqueda cuando Riot acepte la operación.

La integración utiliza interfaces no oficiales de Riot y el registro local de VALORANT para detectar la región. Riot puede cambiar o restringir estas interfaces. La integración con una cuenta real está pendiente de validación.

## Probar sin PC

En Android pulsa **Probar sin PC** y elige League o VALORANT. La demo de League incluye búsqueda, selección, runas y aspectos. La de VALORANT funciona sin conexión e incluye modos, búsqueda, selección de agentes, invitaciones y una colección de ejemplo con variantes. Los cambios son temporales y no afectan a las cuentas de juego.

## Cómo funciona

```text
Android ── HTTPS local :8787 ──► Puente Node.js ──► Cliente de League
   └──── descubrimiento UDP :8788 ────┘
                          Bandeja Windows (C#)
```

Android verifica la huella del certificado del puente. El QR contiene un secreto de un solo uso y el PIN utiliza un intercambio SRP. La sesión se mantiene en la red local. El puente accede a la API local del cliente de League para consultar el estado y ejecutar las acciones solicitadas.

Usa una red de confianza y permite el tráfico de Windows solo en redes privadas. Android puede solicitar permisos de cámara, notificaciones e instalación de actualizaciones.

## Desarrollo

### Windows

Requisitos de compilación: PowerShell, .NET Framework 4.8 y Node.js 24 x64.

```powershell
./windows/build.ps1
```

El script prepara el entorno portable y genera `build/DraftLink-Windows.zip`.

### Android

Instala el SDK Android 36.1 y Gradle 9.3.1. Desde la raíz:

```sh
node artwork.mjs
gradle :app:assembleDebug
```

El script de recursos obtiene retratos de Data Dragon y CommunityDragon. El repositorio no incluye el wrapper de Gradle. Para actualizar una instalación existente, firma el APK con la misma clave que la versión instalada.

### Actualización local durante el desarrollo

Desde PowerShell, en la raíz del proyecto:

```powershell
./scripts/dev.ps1
```

El script vigila los cambios, recompila Windows y Android y reinicia RemoteQueue Dev en Windows. Con un dispositivo Android autorizado por ADB mediante USB o depuración inalámbrica, instala la versión Dev y la reabre si estaba activa. Vincula ambas versiones Dev por QR o PIN la primera vez.

Antes de empezar, cierra RemoteQueue de producción para liberar los puertos del puente. Android Dev usa el identificador `dev.draftlink.dev` y puede convivir con la app normal. Windows Dev guarda su vínculo por separado. Ctrl+C detiene la vigilancia y deja la aplicación de Windows abierta.

Requiere .NET Framework 4.8, Node.js 24, SDK Android 36.1, Gradle 9.3.1 y ADB. Si faltan los recursos gráficos, ejecuta `node artwork.mjs` una vez. La primera compilación puede descargar dependencias. El script reutiliza las dependencias de Windows de `build/Windows` o del ZIP local disponible en `outputs/`.

Opciones disponibles

- `./scripts/dev.ps1 -Once` compila y despliega una vez.
- `./scripts/dev.ps1 -BuildOnly -Once` solo compila.
- `./scripts/dev.ps1 -SkipWindows` o `-SkipAndroid` limita el flujo.
- `./scripts/dev.ps1 -Serial <id>` selecciona un dispositivo si hay varios conectados.
- `./scripts/dev.ps1 -Gradle <ruta-a-gradle.bat>` indica la instalación de Gradle.

Este flujo es local y no publica releases ni modifica las actualizaciones de la versión normal.

### Pruebas

```sh
node --test league.test.mjs loadout.test.mjs valorant.test.mjs
```

Las pruebas usan respuestas simuladas. La integración con League, las notificaciones y la interfaz requieren también pruebas en dispositivos reales.

### Publicar una versión

Incrementa `versionCode` y `versionName` en `app/build.gradle` y la versión en `windows/Updates.cs`. Compila ambos paquetes y publica una release estable con `DraftLink.apk` y `DraftLink-Windows.zip`. El ZIP debe contener la carpeta portable. Los clientes verifican el digest SHA-256 de GitHub.

## Créditos

Proyecto independiente sin afiliación ni respaldo de Riot Games. Recursos de [Data Dragon](https://developer.riotgames.com/docs/lol#data-dragon) y [CommunityDragon](https://communitydragon.org/). Lectura QR con [ZXing](https://github.com/zxing/zxing) y generación con [QRCoder](https://github.com/codebude/QRCoder).
