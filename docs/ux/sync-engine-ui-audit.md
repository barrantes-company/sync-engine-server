# Auditoría de interfaz, diseño, efectos y animaciones

## Alcance

Revisión estática de `public/index.html`, `public/style.css`, `public/theme.css`, `public/visual-refinement.css`, `public/sync-effects.css` y los recursos Android bajo `android/app/src/main`. No sustituye una prueba visual en navegador con capturas comparativas ni una prueba física en dispositivos Android.

## 1. Estructura de interfaz web

### Estructura actual

La interfaz se organiza en:

1. Overlay de autenticación.
2. Rail lateral de navegación.
3. Columna de lista de chats/contactos/canales.
4. Panel principal de conversación.
5. Drawers para perfil, configuración, contacto y medios.
6. Modales para llamadas, archivos y acciones secundarias.

En escritorio se usan tres zonas: rail, lista de 360 px y conversación flexible. En móvil, el estado se controla con `mobile-view-contacts`, `mobile-view-chat` y `mobile-view-calls`, ocultando una superficie y mostrando la siguiente.

### Evaluación

**Fortalezas**

- El chat tiene una jerarquía espacial reconocible.
- La lista y la conversación pueden conservar contexto en escritorio.
- El patrón drawer permite editar perfil y preferencias sin abandonar el workspace.
- Hay estados vacíos, búsqueda, no leídos y navegación de retorno en móvil.

**Riesgos**

- El rail contiene demasiados destinos para una experiencia pública de chat.
- El mismo shell debe servir a chats privados, canales, llamadas, medios y administración.
- En móvil, ocultar paneles mediante clases de estado puede producir pérdida de contexto si no se anuncia el cambio al lector de pantalla.
- Los drawers y modales pueden competir con la conversación y el teclado virtual.

### Recomendaciones estructurales

- Mantener **Chats** como destino principal.
- Convertir **Nuevo chat** en la acción primaria del estado vacío y de la lista.
- Mover funciones institucionales a un espacio de administración separado.
- Usar navegación inferior en móvil para dos o tres destinos frecuentes.
- Conservar un único patrón de panel: drawer para tareas contextuales y modal solo para decisiones bloqueantes.
- Añadir encabezado persistente de contexto en móvil: “Chats”, “Canales” o “Configuración”.

## 2. Sistema visual

### Identidad

- Azul marino como superficie de confianza.
- Dorado como acento de marca y acción.
- Cian y azul como señales de conexión y actividad.
- Bordes suaves, tarjetas redondeadas y sombras de baja densidad.

### Deuda de estilos

- `style.css` y `theme.css` contienen estructuras muy similares.
- `visual-refinement.css` añade múltiples rondas de overrides, algunos con `!important`.
- Hay varios conjuntos de tokens (`--vr-*`, `--se-*` y variables de tema) que no parecen estar consolidados en un solo contrato.
- La composición final depende mucho del orden de carga y de la especificidad.

### Recomendaciones visuales

1. Definir tokens únicos para color, espacio, radio, sombra y movimiento.
2. Designar una sola hoja fuente y generar el CSS derivado.
3. Reducir `!important` a excepciones documentadas.
4. Crear variantes explícitas: `personal`, `institutional`, `high-contrast` y `reduced-motion`.
5. Reservar el dorado para acciones primarias y estados de marca; no usarlo en todos los bordes y adornos.

## 3. Efectos y animaciones web

### Efectos existentes

- Entrada del header, workspace, sidebar y contenido.
- Entrada del estado vacío del chat.
- Respiración continua del icono vacío.
- Ripple en selección del rail.
- Entrada escalonada de contactos y canales.
- Entrada de modal y sheet de perfil.
- Pulso de conexión.
- Shimmer en acciones con hover.
- Microinteracciones de hover, active, focus y selección móvil.
- Blur de fondo en la columna lateral.

### Lo que funciona

- Las duraciones son generalmente cortas y usan curvas de aceleración suaves.
- La interfaz contempla `prefers-reduced-motion`.
- Los efectos están asociados a eventos reconocibles: entrada, selección, foco y conexión.
- La entrada escalonada de la lista puede ayudar a percibir orden.

### Riesgos

- Hay demasiadas animaciones simultáneas: entrada de shell, lista, estado vacío, pulso de conexión y adornos del composer.
- Un pulso continuo en la conexión puede confundirse con actividad real o urgencia.
- Ripple, shimmer, scale y glow mezclados pueden hacer que la marca parezca promocional en una herramienta que debe transmitir confianza.
- La animación escalonada puede repetirse cuando se rerenderiza la lista, produciendo fatiga visual.
- El soporte de movimiento reducido está repartido en varios bloques y puede quedar incompleto cuando se agregan nuevos efectos.

### Sistema de movimiento recomendado

| Nivel | Uso | Duración sugerida |
|---|---|---:|
| 0 | Cambio de color, foco, estado de envío | 120–180 ms |
| 1 | Entrada de panel, drawer o conversación | 220–320 ms |
| 2 | Éxito, error o confirmación importante | 320–450 ms, una vez |
| 3 | Estado continuo de conexión | Solo si comunica estado real; muy sutil |

Reglas:

- Una sola animación dominante por pantalla.
- No animar cada fila después de una actualización incremental.
- No usar movimiento continuo para decoración en el composer.
- Animar transform y opacity; evitar animar dimensiones que provoquen reflow.
- Desactivar también filtros, blur, shimmer, box-shadow animado y delays bajo `prefers-reduced-motion`.
- Mantener la misma semántica de movimiento en web y Android.

## 4. Responsive y móvil

### Observado

- Breakpoints para tablet, escritorio estrecho y móvil.
- Uso de `100dvh`, safe areas y cambios de panel por estado.
- Composer adapta el botón de enviar y mantiene controles táctiles.
- El rail se conserva en ciertas dimensiones y cambia el contenido visible en otras.

### Riesgos

- Varias capas de media queries pueden generar resultados distintos según el orden de CSS.
- El composer debe probarse con teclado virtual abierto, orientación horizontal y pantallas pequeñas.
- Un rail de 76–84 px consume una parte considerable del ancho en teléfonos.
- Drawers de perfil y medios requieren control estricto del foco y del scroll.

### Recomendaciones

- Definir tres layouts explícitos: móvil, tablet y escritorio.
- En móvil usar navegación inferior o menú contextual, no un rail permanente.
- Probar 320 px, 360 px, 390 px, 768 px, 1024 px y 1440 px.
- Validar teclado virtual, safe-area inferior y rotación.
- Mantener el composer visible sin ocultar el último mensaje.

## 5. Android

### Interfaz actual

- `MainActivity` construye una pantalla de configuración mediante vistas nativas.
- Usa tarjeta oscura, tipografía clara, acento dorado, switches y selector de zona horaria.
- El widget utiliza `RemoteViews` y varias composiciones visuales.
- Los efectos del contenido web Android incluyen fade, pulse, highlight, pop-in y movimiento de fondo.

### Evaluación

**Fortalezas**

- Consistencia de color con la web.
- Preferencia explícita para desactivar animaciones.
- Widget con variantes visuales y acciones diferenciadas.

**Riesgos**

- La pantalla de ajustes agrupa apariencia, avisos y zona horaria sin una progresión de onboarding.
- El usuario puede interpretar la app como cliente completo aunque la conversación ocurra en web.
- Las animaciones del widget deben respetar batería, accesibilidad y actualización periódica.

### Recomendaciones Android

- Añadir una introducción de una pantalla que explique el papel de companion.
- Separar “Conexión”, “Avisos”, “Widget” y “Apariencia”.
- Mostrar última sincronización y estado de sesión.
- Usar animación solo al cambiar estado, no en cada refresco periódico.
- Revisar `contentDescription` del widget: no dejar contenido importante marcado como no accesible.

## 6. Matriz de prioridad

### P0

- Consolidar la jerarquía de navegación para que el chat sea el centro.
- Definir un sistema de movimiento reducido y coherente.
- Validar composer, foco y teclado en móvil.

### P1

- Unificar tokens y reducir duplicación entre hojas CSS.
- Separar experiencia personal y administración B2B.
- Añadir estados de conexión y sesión visibles en Android.

### P2

- Crear variantes de marca por tenant.
- Añadir animaciones de éxito y error con semántica común.
- Producir una librería de componentes para Figma y CSS.

## 7. Evidencia y límites

- La estructura se verificó en el HTML y CSS del workspace.
- Las animaciones se verificaron mediante reglas `@keyframes`, `transition`, media queries y ajustes Android.
- La evidencia visual disponible son capturas estáticas; no se ejecutó una matriz nueva de navegadores o dispositivos en esta revisión.
- No se debe considerar validada la fluidez, consumo de batería o accesibilidad física de Android hasta probar dispositivos reales.

## 8. Dirección elegida: Chats como centro de navegación

### Objetivo

Hacer que una persona pueda abrir SYNC ENGINE, encontrar una conversación y responder sin interpretar primero la arquitectura de workspace.

### Navegación propuesta

#### Escritorio

- **Chats** permanece como destino activo y primera opción del rail.
- La columna intermedia se titula “Conversaciones” y contiene búsqueda, lista y CTA “Nuevo chat”.
- **Contactos** se integra como estado y acción dentro de “Nuevo chat”; no compite como destino principal.
- **Llamadas** queda como vista secundaria accesible desde el chat y desde un grupo “Más”.
- **Canales** queda agrupado bajo “Workspace” y se muestra solo cuando la instancia lo habilita.
- **Perfil**, **notificaciones** y **ajustes** quedan en el área inferior del rail.
- La administración institucional queda fuera del rail personal.

#### Móvil

- Navegación inferior con tres destinos máximos: **Chats**, **Actividad** y **Ajustes**.
- “Nuevo chat” como botón de acción flotante o acción primaria fija en la lista vacía.
- Llamadas, canales y contactos se abren como contexto del chat, no como destinos permanentes.
- El botón de retorno debe anunciar “Volver a conversaciones” y devolver el foco a la fila seleccionada.

### Jerarquía visual

1. Título de sección y estado de conexión.
2. CTA “Nuevo chat”.
3. Conversaciones y no leídos.
4. Acciones de conversación: llamar, adjuntar, buscar.
5. Funciones de workspace y administración.

### Componentes Figma requeridos

- `NavigationRail / ChatActive`.
- `NavigationRail / Secondary`.
- `ConversationList / Default`, `Unread`, `Empty`, `Loading`, `Error`.
- `NewChatButton / Primary`.
- `WorkspaceFeature / Available`, `Locked`, `Hidden`.
- `MobileBottomNav / ChatsActive`.
- `ContextBackButton / ConversationList`.

### Reglas de comportamiento

- El estado activo debe comunicar sección con icono, texto y forma; nunca solo color.
- El badge de no leídos pertenece a Chats y no debe competir con el CTA.
- Las funciones no habilitadas por plan o tenant no deben aparecer como botones muertos.
- Al cambiar de vista, conservar la conversación activa y el scroll cuando sea posible.
- En móvil, una transición de lista a conversación debe ser una sola animación de panel; no combinarla con entrada escalonada de todas las filas.

### Validación antes de implementar

- Cinco usuarios generales deben encontrar “Nuevo chat” sin ayuda.
- El usuario debe distinguir chat privado y canal en menos de cinco segundos.
- El cambio de lista a conversación debe conservar contexto y permitir volver con un gesto o botón.
- Un administrador debe encontrar la administración institucional sin que aparezca en el flujo personal.
- La variante móvil debe funcionar a 320 px de ancho con teclado virtual abierto.
