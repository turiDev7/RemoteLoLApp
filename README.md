# DraftLink

Control de la fase previa a una partida de League of Legends desde Android. El móvil se comunica con un proceso de la bandeja de Windows a través de la red local.

**Versión 0.4 experimental** · Android 8 o posterior · Windows x64 · Un móvil por sesión

## Conexión en tres pasos

1. Extrae el ZIP de Windows completo y abre **DraftLink.exe**. El icono de la D aparecerá en la bandeja, a veces dentro del menú de iconos ocultos.
2. Haz doble clic en la D. En el móvil, abre DraftLink y escanea el QR o escribe las ocho cifras del PIN. Ambos dispositivos deben estar en la misma red privada.
3. Abre League en el PC. La pantalla del móvil cambia con la fase de la partida. Cierra la ventana de Windows para dejar el programa en la bandeja. Haz clic derecho en el icono para desconectar o salir.

| Vinculación | Sesión activa |
| --- | --- |
| ![Ventana de conexión con códigos de ejemplo](docs/preview.png) | ![Confirmación de emparejamiento](docs/paired.png) |

Capturas de la ventana de Windows con datos de prueba. Los códigos de la imagen son ficticios.

## Demostración

Pulsa **Probar sin PC** en Android. En la sala puedes buscar a un amigo de ejemplo o pulsar **Buscar partida**. Después de unos segundos, acepta la partida simulada, veta un campeón y selecciona otro. Abre **Páginas y editor de runas** para probar el editor. Los cambios de la demo son temporales y no llegan al cliente de League. Usa la flecha inferior para preseleccionar y confirma con **Banear** o **Fijar**. El lápiz edita la página activa y cada hechizo se cambia con un toque. Tras fijar campeón, abre **Aspectos** para probar el selector. La demo incluye un catálogo de ejemplo sin consultar tu inventario. Los 173 retratos de campeón del parche 16.24.1 están incluidos en el APK. Los avatares de invocador requieren conexión a Internet.

## Funciones

- Sala con posiciones, salida e invitaciones entrantes y salientes. Puedes aceptar o rechazar invitaciones pendientes desde el inicio o la sala.
- Summoner’s Rift (Swiftplay, Draft Pick, Ranked Solo/Duo, Ranked Flex), Classic Rift (Classic 5v5), ARAM (Mayhem y normal), Arena 3x6 y Practice Tool. La disponibilidad depende del cliente y la región.
- Búsqueda y cancelación de cola, aceptación y rechazo manuales.
- Campeones con buscador y retratos. Preselección, veto y elección con comprobación del turno en el PC. El cliente decide si el campeón está disponible.
- Solicitud y respuesta a intercambios de posición y orden cuando el cliente los expone.
- Barra inferior con la página activa, el lápiz y dos hechizos de aplicación inmediata. Selector de aspectos disponibles para el campeón fijado. El editor permite cambiar las dos ramas, cuatro runas principales del catálogo de 62 runas de 26.24, dos secundarias y tres fragmentos. Guardar sobrescribe la página editable seleccionada previa confirmación.

## Arquitectura

```text
Android (Java) ── HTTPS 8787 ──► puente local (Node.js) ──► cliente de League
     │                                ▲
     └── descubrimiento UDP 8788      │ inicio y cierre
                             bandeja de Windows (C#)
```

El ejecutable incluye su entorno en la carpeta portable. El puente arranca al abrir la ventana. El QR incorpora la huella del certificado temporal y un secreto de un solo uso. El PIN utiliza un intercambio SRP con seis intentos por sesión. Los códigos caducan a los tres minutos. La sesión termina al desconectar o tras quince minutos sin actividad. El móvil consulta el estado en primer plano cada 1,2 segundos.

Usa una red privada de confianza. Si Windows solicita permiso de red, limita el acceso a redes privadas. No abras puertos en el router. Si el PIN falla en una red que bloquea la difusión UDP, prueba el QR. Windows selecciona automáticamente una dirección privada y prioriza los adaptadores LAN con puerta de enlace. Generar códigos nuevos desconecta al dispositivo anterior.

Si League está en una ruta personalizada, abre el cliente antes de generar los códigos. También puedes definir LEAGUE_LOCKFILE con la ruta del archivo lockfile. No publiques el archivo, las claves de sesión ni capturas de códigos activos.

## Desarrollo

- **Windows** · Node.js 24 x64 y .NET Framework 4.8. Ejecuta `./windows/build.ps1` desde PowerShell. El script obtiene QRCoder, comprueba su hash y empaqueta el entorno local en `build/DraftLink-Windows.zip`.
- **Android** · Android Studio, SDK 36.1 y Gradle 9.3.1 instalado. Con Node.js 24 y curl disponibles, ejecuta `node artwork.mjs` desde la raíz para obtener los iconos de [Data Dragon](https://developer.riotgames.com/docs/lol#data-dragon) y CommunityDragon. A continuación ejecuta `gradle :app:assembleDebug`. El repositorio no incluye el wrapper.
- **Pruebas** · Ejecuta `node --test league.test.mjs loadout.test.mjs`. Las pruebas usan datos simulados y no modifican tu cuenta.

## Actualizaciones desde GitHub

Las aplicaciones consultan las releases públicas de `turiDev7/RemoteLoLApp`. Android comprueba al abrir y programa comprobaciones periódicas cuando hay red. Si hay una versión nueva, ofrece actualizar o cancelar. Android solicita permiso para instalar desde DraftLink y confirma la instalación mediante su instalador. Tras instalar intenta reabrir la app y ofrece una notificación de apertura si el sistema limita el inicio en segundo plano.

Windows comprueba al abrir la ventana y permite buscar o instalar manualmente. El actualizador cierra el puente, reemplaza los archivos de la carpeta portable y abre DraftLink de nuevo. La carpeta debe permitir escritura.

Para publicar una actualización, incrementa `versionCode` y `versionName` en `app/build.gradle` y la versión de `windows/Updates.cs`. Compila el APK con la misma clave de firma que la versión instalada. Publica una release estable con una etiqueta como `v0.7.0` y adjunta los archivos `DraftLink.apk` y `DraftLink-Windows.zip`. El ZIP debe contener la carpeta `Windows` generada por el script. Los clientes requieren el digest SHA-256 que GitHub expone para cada archivo.

## Estado de validación

Se han probado en PC el inicio del puente, la lectura del QR con ZXing, el PIN, la detección local y el rechazo de códigos reutilizados. Falta validar en Android físico y con el cliente real, especialmente las invitaciones, los aspectos, la práctica, los intercambios y las diferencias entre modos. El cliente local puede cambiar entre parches. La aplicación no controla al personaje durante una partida.

Proyecto independiente sin afiliación ni respaldo de Riot Games. Datos y retratos de League of Legends a través de [CommunityDragon](https://communitydragon.org/). Lectura de QR con [ZXing](https://github.com/zxing/zxing) y generación con [QRCoder](https://github.com/codebude/QRCoder).
