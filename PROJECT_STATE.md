# Estado de DraftLink

Base publicada en GitHub: DraftLink 0.5. Android se vincula al proceso de la bandeja de Windows mediante QR o PIN en la red local.

## Funciones implementadas

- Crear y abandonar salas, seleccionar modo, elegir posiciones, buscar o cancelar partida, aceptar o rechazar manualmente.
- Enviar y responder invitaciones. La lista muestra primero los amigos conectados y usa las carpetas disponibles del cliente.
- Selección de campeón con retratos, intención de pick, preselección en pick o ban, confirmación manual y controles de intercambio de posición u orden.
- Barra de runas y hechizos, cambios inmediatos de hechizos y editor de runas del parche 26.24.
- Selector visual de skins tras fijar campeón, con candado para las que el cliente no permite equipar. La demo simula el recorrido sin enviar acciones a League.

## Cambios de esta tarea

- La fase de planificación escribe en la acción local de pick sin completarla. La prueba cubre la separación del veto.
- Practice Tool envía el identificador 3140 con la configuración de sala personalizada.
- Mientras el móvil está vinculado, Android puede vigilar las partidas en segundo plano mediante un servicio visible. La notificación permite aceptar o rechazar manualmente. En Android 13 o posterior requiere permiso de notificaciones.

## Pendiente

- Verificar en League abierto si el cambio resuelve HTTP 500 y si el cliente admite la escritura de intención durante los 15 segundos iniciales.
- Probar la notificación, sus dos acciones y la recuperación de la sesión en un dispositivo físico.
- Validar modos temporales, intercambios, inventario de skins e invitaciones con cuentas reales.

Las 15 pruebas automatizadas del puente pasan con respuestas simuladas.
