# SYNC ENGINE — Flujo y especificación para Figma

## Principio de arquitectura UX

Diseñar una experiencia personal de mensajería como núcleo y añadir capacidades de workspace por progresive disclosure. La personalización B2B debe funcionar mediante configuración de tenant, tema, módulos y permisos; no mediante copias divergentes de la interfaz.

## Decisión de producto Android

### Fase 1 — Companion web recomendado

Android seguirá siendo un companion de bajo coste operativo para:

- notificaciones FCM;
- widget de mensajes no leídos y llamadas perdidas;
- acceso directo a una conversación web;
- preferencias locales de widget, zona horaria y avisos.

Esta opción conserva una sola experiencia de mensajería, reduce divergencia entre web y Android y permite validar adopción pública antes de duplicar la lógica de conversaciones, archivos, llamadas y sincronización offline.

### Fase 2 — Cliente nativo condicionado por evidencia

La evolución a cliente nativo debe activarse solo si se cumplen señales medibles:

- uso recurrente del widget y de notificaciones;
- abandono atribuible a abrir el navegador;
- demanda de chat offline, llamadas o archivos sin navegador;
- necesidad institucional de distribución administrada, MDM o políticas nativas;
- volumen suficiente para mantener paridad funcional y soporte Android.

El cliente nativo debe empezar por el flujo de mayor valor —inicio de sesión, lista de chats, conversación y deep links— y reutilizar contratos de API existentes. No debe iniciar como una copia completa de todos los módulos web.

### Criterio de salida de la Fase 1

Antes de construir un cliente nativo, instrumentar:

- apertura de notificación → conversación correcta;
- tiempo desde notificación hasta lectura;
- sesiones que abandonan tras abrir el navegador;
- frecuencia de errores de sesión o URL del workspace;
- activación y uso del widget;
- solicitudes de usuarios o clientes B2B relacionadas con una app nativa.

**Decisión actual:** companion web primero; cliente nativo después, condicionado por estas métricas y por demanda institucional demostrable.

## Flujo público general

### 1. Entrada

- Pantalla de bienvenida con propuesta de valor en una frase.
- Acciones: **Iniciar sesión**, **Crear cuenta**.
- Enlace secundario: **Usar invitación o código de organización**.

### 2. Registro

- Nombre visible.
- Correo y verificación.
- Contraseña.
- Confirmación con ID SYNC, botón copiar y opción compartir.
- Estado recuperable si el usuario abandona la verificación.

### 3. Inicio vacío

- Título: “Tus conversaciones”.
- CTA principal: “Nuevo chat”.
- Acciones secundarias: “Agregar por ID”, “Importar invitación” y “Explorar canales” solo si están habilitados.
- Texto de ayuda que explique la diferencia entre contacto y canal.

### 4. Lista y conversación

- Lista con avatar, nombre, último mensaje, hora y no leídos.
- Búsqueda por contacto y contenido.
- Vista de conversación con encabezado estable, historial, composer y estado de conexión.
- Composer con texto como acción principal; archivos, audio, llamada y más como acciones secundarias.
- Estados de envío accesibles y reintento explícito.

### 5. Notificación y deep link

- La notificación debe indicar remitente, contexto y acción.
- Al pulsar, abrir la conversación o canal exacto.
- Si la sesión expiró, conservar el destino y devolver al mismo contexto tras autenticación.

### 6. Android companion

- Primera ejecución: explicar “Android muestra avisos y abre tus conversaciones en el workspace web”.
- Configuración: servidor, zona horaria, contadores, animación y notificaciones.
- Widget: mensaje no leído, llamadas perdidas, estado de sesión y acciones directas.
- Estado sin sesión: CTA “Iniciar sesión en el workspace”.
- Estado sin conexión: última actualización y acción “Reintentar”.

## Flujo B2B

### Administración de instancia

- Identidad: logo, nombre, color de acento y dominio.
- Módulos: chats privados, canales, llamadas, archivos, exportación.
- Roles: propietario, administrador, moderador y miembro.
- Invitaciones: enlace, código o correo.
- Políticas: retención, notificaciones, límites y soporte.
- Vista previa de marca antes de publicar cambios.

### Separación de contextos

- **Usuario:** chats, contactos, llamadas, perfil y notificaciones.
- **Organización:** usuarios, roles, canales, marca, módulos, auditoría y facturación.
- No mostrar administración institucional en el rail personal salvo que el usuario tenga permisos.

## Recomendaciones visuales

- Mantener la base oscura azul marino y acento dorado como identidad, pero definir tokens por tenant.
- Reducir estilos y reglas duplicadas entre `style.css`, `theme.css`, `utilities.css` y `visual-refinement.css`.
- Reservar el rail lateral para escritorio; usar navegación inferior o barra contextual en móvil.
- Aumentar la jerarquía del CTA “Nuevo chat” frente a “+ Canal”.
- Mantener densidad baja en la lista de contactos y usar estados de carga, vacío y error consistentes.

## Accesibilidad para diseño y desarrollo

- Contraste mínimo WCAG AA: 4.5:1 para texto normal y 3:1 para texto grande.
- Objetivos táctiles de al menos 44 × 44 px en web móvil y Android.
- Nunca comunicar estado solo con color; combinar texto, icono y forma.
- Orden de foco: navegación, búsqueda, lista, conversación, composer y acciones secundarias.
- `aria-current` o equivalente para vista activa; los badges de no leídos deben anunciarse.
- Errores de autenticación, envío y conexión con `role="alert"` o región viva.
- Respetar `prefers-reduced-motion` y el ajuste de animaciones Android.
- Texto redimensionable al 200% sin cortar mensajes ni acciones.
- Etiquetas explícitas para iconos del rail y para cada control del widget.

## Métricas recomendadas

- Tiempo desde apertura hasta primer mensaje.
- Porcentaje que completa registro y verificación.
- Porcentaje que agrega al menos un contacto.
- Mensajes fallidos y reintentos por sesión.
- Aperturas de notificación que llegan al contexto correcto.
- Activación de notificaciones y uso del widget.
- Para B2B: tiempo de configuración de instancia, invitaciones aceptadas y tickets por permisos.

## Handoff para Figma

1. Diseñar primero los estados de entrada, vacío, error, offline y sesión expirada.
2. Prototipar el flujo “crear cuenta → agregar contacto → enviar mensaje”.
3. Prototipar el retorno desde una notificación Android a una conversación.
4. Crear variantes de tenant mediante tokens, no duplicando pantallas.
5. Validar con usuarios generales antes de añadir más funciones al rail.

## Validación contra la implementación actual

| Paso | Implementación observada | Estado UX | Ajuste recomendado |
|---|---|---|---|
| Registro | El formulario solicita usuario, correo, nombre y contraseña; después envía código y muestra OTP | **Parcial** | Mantener el paso técnico, pero añadir progreso, explicación del correo y recuperación de sesión |
| Confirmación | `verify-code` autentica y ejecuta `showApp()` directamente | **Parcial** | Mostrar una confirmación con ID SYNC, copiar, compartir e instrucciones para agregar contactos |
| Agregar contacto | El usuario escribe el ID en `contact-search-input`, pulsa `+ ID` o Enter; el contacto se agrega y se selecciona automáticamente | **Funcional, poco guiado** | Renombrar a “Nuevo chat” y explicar búsqueda por nombre frente a ID |
| Primer mensaje | El composer requiere un contacto activo; texto online usa Socket.IO y texto offline se guarda en IndexedDB | **Funcional** | Hacer visible el estado pendiente, reintento y confirmación de entrega |
| Error | Errores de autenticación y contacto aparecen en regiones de alerta; otros estados usan notificaciones emergentes | **Parcial** | Unificar alertas inline, toast y estados persistentes con el mismo lenguaje |
| Móvil | La selección de contacto cambia a `mobile-view-chat`; existe botón para volver a contactos | **Funcional** | Validar foco, altura del teclado y acceso al composer con una mano |

## Plan de validación del prototipo

### Escenario principal

1. Crear una cuenta nueva.
2. Completar verificación sin recargar.
3. Copiar o compartir el ID generado.
4. Agregar un contacto válido.
5. Abrir la conversación.
6. Enviar un primer mensaje.
7. Simular pérdida de conexión.
8. Confirmar que el mensaje queda pendiente y se reenvía al recuperar conexión.

### Criterios de aceptación

- El usuario entiende qué debe hacer en cada pantalla sin instrucciones externas.
- El ID SYNC aparece con una acción de copiar y una explicación de uso.
- El CTA principal después de registrarse es “Agregar contacto” o “Nuevo chat”.
- El primer mensaje tiene un estado visible en menos de un segundo.
- Un fallo de conexión no borra el texto ni genera duplicados.
- La conversación se conserva después de recargar o volver desde una notificación.
- El flujo puede completarse con teclado en escritorio y con una mano en Android.

### Evidencia pendiente

La revisión de código confirma el recorrido técnico, pero todavía no constituye una prueba de usabilidad con personas externas. Falta validar comprensión, tiempos y abandono con al menos cinco usuarios generales y, por separado, con un administrador institucional.
