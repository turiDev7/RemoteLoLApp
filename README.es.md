# RemoteQueue

Controla la sala y la selección de campeones o agentes de **League of Legends** y **VALORANT** desde Android. RemoteQueue conecta el móvil con el cliente del PC mediante un puente local de Windows.

[Read in English](README.md)

Consulta [Seguridad](SECURITY.md) para conocer las medidas de vinculación, actualización y revisión antivirus.

La aplicación está diseñada para la fase previa a la partida. El cliente de League sigue ejecutándose en el PC y determina qué acciones están disponibles.

**Versión 0.8.2** · Android 8 o posterior · Windows x64

## Capturas

| Conector de Windows | Vinculación Android |
| --- | --- |
| <img src="docs/screenshots/windows-es.png" width="480" alt="Panel de conexión de Windows con QR y PIN de ejemplo"> | <img src="docs/screenshots/android-start.png" width="250" alt="Vinculación Android"> |

### Idioma

Pulsa la bandera en Android para cambiar entre español e inglés. La aplicación guarda la preferencia.
El conector de Windows permite elegir español o inglés en Ajustes y desde la barra lateral. El QR y el PIN mostrados son ejemplos.

<img src="docs/screenshots/language-es.png" width="480" alt="Ajustes y selector de idioma de Windows">

### League of Legends

| Sala | Modos | Posiciones prioritarias |
| --- | --- | --- |
| <img src="docs/screenshots/android-lobby.png" width="230" alt="Sala de League"> | <img src="docs/screenshots/android-modes.png" width="230" alt="Modos de League"> | <img src="docs/screenshots/android-roles.png" width="230" alt="Posiciones prioritarias"> |

| Amigos | Confirmación | Selector de campeones |
| --- | --- | --- |
| <img src="docs/screenshots/android-friends.png" width="230" alt="Selector de amigos"> | <img src="docs/screenshots/android-ready.png" width="230" alt="Confirmación de partida"> | <img src="docs/screenshots/android-champions.png" width="230" alt="Selector de campeones"> |

| Selección | Picks rivales simultáneos | Aspectos |
| --- | --- | --- |
| <img src="docs/screenshots/android-draft.png" width="230" alt="Selección de campeón"> | <img src="docs/screenshots/android-enemy-turns.png" width="230" alt="Dos contadores rivales"> | <img src="docs/screenshots/android-skins.png" width="230" alt="Aspectos de campeón"> |

| Páginas de runas | Crear página de runas | Editor de runas |
| --- | --- | --- |
| <img src="docs/screenshots/android-runes.png" width="230" alt="Páginas de runas"> | <img src="docs/screenshots/android-create-rune.png" width="230" alt="Crear página de runas"> | <img src="docs/screenshots/android-rune-editor.png" width="230" alt="Editor de runas"> |

| Autoaceptar partidas | Fase de vetos | Fase de preselección |
| --- | --- | --- |
| <img src="docs/screenshots/android-autoaccept.png" width="230" alt="Autoaceptar partidas"> | <img src="docs/screenshots/android-ban.png" width="230" alt="Fase de vetos"> | <img src="docs/screenshots/android-prepick.png" width="230" alt="Fase de preselección"> |

| Intercambio de orden de pick | Intercambio de rol |
| --- | --- |
| <img src="docs/screenshots/android-pick-order-swap.png" width="230" alt="Solicitud de intercambio de orden en sala 5v5"> | <img src="docs/screenshots/android-role-swap.png" width="230" alt="Solicitud de intercambio de rol en sala 5v5"> |

| Chat de selección | Confirmación de dodge |
| --- | --- |
| <img src="docs/screenshots/android-chat.png" width="230" alt="Chat de selección"> | <img src="docs/screenshots/android-dodge.png" width="230" alt="Confirmación de dodge"> |

### VALORANT

| Sala | Modos de juego | Búsqueda |
| --- | --- | --- |
| <img src="docs/screenshots/valorant-lobby.png" width="230" alt="Sala de VALORANT"> | <img src="docs/screenshots/valorant-modes.png" width="230" alt="Modos de VALORANT"> | <img src="docs/screenshots/valorant-queue.png" width="230" alt="Búsqueda de VALORANT"> |

| Selección | Agentes | Colección |
| --- | --- | --- |
| <img src="docs/screenshots/valorant-select.png" width="230" alt="Selección de agente"> | <img src="docs/screenshots/valorant-agents.png" width="230" alt="Selector de agentes"> | <img src="docs/screenshots/valorant-collection.png" width="230" alt="Colección de armas"> |

| Aspectos de un arma |
| --- |
| <img src="docs/screenshots/valorant-skins.png" width="230" alt="Aspectos y variantes"> |

Las capturas de Android proceden de las demos sin conexión en el emulador. El conector de Windows muestra un QR y un PIN ficticios. No se muestran credenciales reales.

## Qué puedes hacer

- **Salas y colas** — Crear o abandonar salas, elegir modo y posiciones, buscar o cancelar partidas y aceptar o rechazar la confirmación.
- **Amigos** — Invitar desde carpetas expandibles que reflejan la organización del cliente. Los desconectados aparecen en un grupo separado. También puedes responder a invitaciones recibidas.
- **Selección** — Buscar campeones por nombre o posición, preseleccionar, vetar y fijar. Las estrellas doradas indican tus favoritos del cliente de League para cada posición, incluidos campeones fuera del filtro habitual. Consultar nombres públicos y contadores de turno. Toca un aliado para solicitar un intercambio de posición o de orden de pick. Puedes aceptar o rechazar las solicitudes recibidas y salir de la selección con Dodge tras revisar el aviso de penalización. Las posiciones prioritarias se marcan cuando el cliente las comunica.
- **Configuración** — Cambiar hechizos, crear o editar páginas de runas y elegir aspectos disponibles del campeón fijado.
- **Chat** — Leer y enviar mensajes de selección. El historial se actualiza automáticamente mientras el chat está abierto.
- **Avisos** — Activa **Autoaceptar partidas** en League para aceptar confirmaciones pendientes. El puente del PC reintenta mientras la opción esté activa y League comunique una confirmación pendiente. Si tarda, la app ofrece los controles manuales. También puedes responder desde la notificación. Concede el permiso de notificaciones para los avisos en segundo plano. El sonido original inspirado en League se puede silenciar desde la pantalla de modos.
- **Idioma** — Pulsa la bandera en Android o usa el selector del conector de Windows. Cada dispositivo guarda su preferencia. VALORANT comparte el idioma de Android.
- **Actualizaciones** — Windows puede instalar releases estables automáticamente al activar **Actualización automática** en la bandeja. Android comprueba periódicamente y solicita la aprobación del instalador. Ambos verifican la descarga.

Los modos y acciones disponibles dependen del cliente, la región y la fase de la sesión.

## Cómo conectar

1. Descarga `DraftLink.apk` y `DraftLink-Windows.zip` desde [Releases](https://github.com/turiDev7/RemoteQueue/releases) cuando haya una versión publicada. Si todavía no hay releases, compila ambos paquetes siguiendo las instrucciones de desarrollo.
2. Extrae **todo** `DraftLink-Windows.zip` y ejecuta `DraftLink.exe` desde la carpeta portable. Abre League en el PC.
3. Haz doble clic en el icono de la bandeja de Windows para ver el QR y el PIN.
4. Instala el APK en Android y permite la instalación desde esa fuente si se solicita. Escanea el QR o introduce el PIN de ocho cifras. Ambos dispositivos deben estar en la misma red privada.
5. Cierra la ventana de Windows para dejar el puente en la bandeja. Android mostrará la fase del cliente y reconectará cuando sea posible.

Si falla el PIN, prueba el QR y comprueba la red privada y el firewall. Los códigos caducan. Generar códigos nuevos invalida la vinculación anterior. No abras puertos en el router ni compartas códigos activos.

Para una instalación de League personalizada, configura `LEAGUE_LOCKFILE` con la ruta del lockfile. No publiques ese archivo ni sus credenciales.

## Jugar con League of Legends

1. Abre League en el PC, vincula Android y elige **League of Legends**.
2. Selecciona modo y posiciones. Invita amigos o responde a invitaciones. El rombo azul indica una posición prioritaria comunicada por el cliente.
3. Activa la autoaceptación si quieres y pulsa **Buscar partida**. Puedes cancelar la búsqueda o responder manualmente.
4. En selección, elige un campeón y confirma el veto o la elección. El reloj muestra la fase y los jugadores activos. Los picks rivales aparecen en rojo, incluso cuando eligen dos a la vez.
5. Usa los controles para cambiar hechizos y runas. Tras fijar un campeón, elige un aspecto o chroma disponible. Abre el chat o solicita un intercambio cuando el cliente lo permita.

La vigilancia en segundo plano requiere que Android siga conectado. Android puede cerrar la aplicación en segundo plano. La aceptación depende de que el cliente del PC y la red estén disponibles.

## VALORANT

1. Abre VALORANT e inicia sesión en Riot Client en el PC. Tras vincular Android, elige **VALORANT**.
2. Abre **Modos de juego** y selecciona una cola disponible. Invita amigos, inicia la búsqueda o cancélala.
3. Preselecciona y fija manualmente un agente disponible. Las selecciones de aliados se actualizan mientras la pantalla está abierta.
4. Abre **Colección de aspectos**, elige un arma y equipa una variante que poseas cuando el cliente lo permita.

La colección muestra aspectos disponibles según los datos de propiedad del cliente, con imágenes del catálogo público. Puedes cambiar el aspecto equipado desde la sala o durante la búsqueda cuando Riot acepte la operación.

La integración utiliza interfaces no oficiales de Riot y el registro local de VALORANT para detectar la región. Riot puede cambiar o restringir estas interfaces. La integración con una cuenta real está pendiente de validación.

## Probar sin PC

En Android pulsa **Probar sin PC** y elige League o VALORANT. La demo de League incluye una sala 5v5, autoaceptación, búsqueda, vetos, preselección, intercambios de rol y de orden de pick, chat, dodge, runas y aspectos. Pulsa ⇄ junto al reloj de fase para simular una solicitud entrante y aceptarla o rechazarla. Las acciones son simuladas. La de VALORANT funciona sin conexión e incluye modos, búsqueda, selección de agentes, invitaciones y una colección con propiedad simulada. Los cambios son temporales y no afectan a las cuentas de juego.

## Cómo funciona

```text
Android ── HTTPS local :8787 ──► Puente Node.js ──► Cliente del juego / servicios de Riot
   └──── descubrimiento UDP :8788 ────┘
                          Bandeja Windows (C#)
```

Android verifica la huella del certificado del puente. El QR contiene un secreto de un solo uso y el PIN utiliza un intercambio SRP. La sesión entre dispositivos se mantiene en la red local. El puente consulta el cliente de League o los servicios de VALORANT para ejecutar las acciones solicitadas.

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

El APK de depuración se guarda en `app/build/outputs/apk/debug/app-debug.apk` y el paquete de Windows en `build/DraftLink-Windows.zip`. Estas compilaciones locales sirven para probar la aplicación cuando no hay una release publicada.

### Actualización local durante el desarrollo

El conector de producción también puede entregar un APK más reciente por la conexión local vinculada y con certificado verificado. Android comprueba el hash, el paquete, la versión y la firma antes de abrir el instalador del sistema. Ambos dispositivos deben estar en la misma red y el conector debe estar abierto. Android solicita permiso y confirmación para instalar.

Para preparar una versión portable de Windows que también entregue actualizaciones Android, firma el APK con la clave de la app instalada y pásalo al script.

```powershell
./windows/build.ps1 -AndroidApk <ruta-del-apk-firmado>
```

Para probar la actualización local de Windows, añade `-StageLocalUpdate`. El ZIP queda en `%LOCALAPPDATA%\DraftLink\updates\incoming` para que el conector instalado lo compruebe automáticamente. Incrementa primero la versión. El actualizador verifica el hash del ZIP y la versión del ejecutable. Las actualizaciones de GitHub requieren una release estable publicada.

La firma de Android se configura mediante las variables de entorno `DRAFTLINK_KEYSTORE`, `DRAFTLINK_KEY_ALIAS`, `DRAFTLINK_STORE_PASSWORD` y `DRAFTLINK_KEY_PASSWORD`. Mantén privadas la clave y las contraseñas.

### Vigilancia durante el desarrollo

Desde PowerShell, en la raíz del proyecto:

```powershell
./scripts/dev.ps1
```

El script vigila los cambios, recompila Windows y Android y reinicia RemoteQueue Dev en Windows. Con un dispositivo Android autorizado por ADB mediante USB o depuración inalámbrica, instala la versión Dev y la reabre si estaba activa. Vincula ambas versiones Dev por QR o PIN la primera vez.

Windows Dev usa los puertos 18787 y 18788 y puede convivir con el conector de producción. Android Dev usa el identificador `dev.draftlink.dev` y se conecta al conector Dev. Windows Dev guarda su vínculo por separado. Ctrl+C detiene la vigilancia y deja la aplicación de Windows abierta.

Para crear el acceso directo del escritorio, ejecuta `./scripts/create-dev-shortcut.ps1`. Abre **RemoteQueue Dev** para iniciar la vigilancia. Mantén su consola abierta para compilar e instalar los cambios locales mediante ADB.

Requiere .NET Framework 4.8, Node.js 24, SDK Android 36.1, Gradle 9.3.1 y ADB. Si faltan los recursos gráficos, ejecuta `node artwork.mjs` una vez. La primera compilación puede descargar dependencias. El script reutiliza las dependencias de Windows de `build/Windows` o del ZIP local disponible en `outputs/`.

Opciones disponibles

- `./scripts/dev.ps1 -Once` compila y despliega una vez.
- `./scripts/dev.ps1 -BuildOnly -Once` solo compila.
- `./scripts/dev.ps1 -SkipWindows` o `-SkipAndroid` limita el flujo.
- `./scripts/dev.ps1 -Serial <id>` selecciona un dispositivo si hay varios conectados.
- `./scripts/dev.ps1 -Gradle <ruta-a-gradle.bat>` indica la instalación de Gradle.

Este flujo es local y no publica releases ni modifica las actualizaciones de la versión normal.

Los cambios del cliente conectado deben reflejarse también en las demos de League y VALORANT. Consulta las [pautas de desarrollo](CONTRIBUTING.md).

### Emulador Android de desarrollo

Abre **RemoteQueue Android Dev** desde el escritorio para compilar la versión Dev local más reciente, iniciar `Medium_Phone`, instalar el APK y abrir la app. Si lo vuelves a abrir, reutiliza el emulador y actualiza la app conservando sus datos. Cierra el emulador al terminar.

Para recrear el acceso directo, ejecuta `./scripts/create-dev-shortcut.ps1`. También puedes ejecutar `./scripts/open-android-dev.ps1` y usar `-Avd <nombre>` para elegir otro dispositivo virtual. El registro está en `build/dev/android-emulator-launch.log`.

### Pruebas

```sh
node --test league.test.mjs loadout.test.mjs valorant.test.mjs
```

Las pruebas usan respuestas simuladas. La integración con League, las notificaciones y la interfaz requieren también pruebas en dispositivos reales.

### Publicar una versión

Incrementa `versionCode` y `versionName` en `app/build.gradle` y la versión y los atributos de ensamblado en `windows/Updates.cs`. Firma el APK con la misma clave de la app de producción instalada. Consulta [Seguridad](SECURITY.md). Compila ambos paquetes y publica una release estable con `DraftLink.apk` y `DraftLink-Windows.zip`. El ZIP debe contener la carpeta portable. Los clientes verifican el digest SHA-256 de GitHub.

## Créditos

Proyecto independiente sin afiliación ni respaldo de Riot Games. Recursos de [Data Dragon](https://developer.riotgames.com/docs/lol#data-dragon) y [CommunityDragon](https://communitydragon.org/). Lectura QR con [ZXing](https://github.com/zxing/zxing) y generación con [QRCoder](https://github.com/codebude/QRCoder).
