# User Journey: conversar con un contacto y volver a la actividad

## Persona principal

- **Quién:** usuario general que instala o abre SYNC ENGINE desde Android o navegador.
- **Objetivo:** iniciar sesión, localizar un contacto, conversar y recibir respuestas aunque cambie de dispositivo.
- **Contexto:** uso cotidiano, con atención limitada y posible conectividad intermitente.
- **Métrica de éxito:** primer mensaje enviado y respuesta entendida sin ayuda externa.

## Etapa 1 — Descubrimiento y confianza

**Qué hace:** llega a la pantalla de autenticación y decide si crear una cuenta.

**Qué piensa:** “¿Para qué necesito un ID? ¿Es una app personal o de empresa?”

**Qué siente:** curiosidad, pero también cautela.

**Fricciones actuales:**

- La marca comunica “Mensajería & Workspace”, pero no explica de inmediato el beneficio para una persona.
- Registro y verificación de correo parecen requisitos antes de mostrar el valor.

**Oportunidades:**

- Explicar en una frase: “Chatea con tus contactos y conserva tus conversaciones sincronizadas”.
- Mostrar privacidad, dispositivos compatibles y qué ocurre con el correo antes de pedirlo.
- Separar claramente “uso personal” de “espacio de organización” cuando el producto B2B esté activo.

## Etapa 2 — Activación

**Qué hace:** verifica correo, crea contraseña y recibe su identificador SYNC.

**Qué piensa:** “¿Debo compartir este ID? ¿Podré cambiarlo?”

**Qué siente:** avance, pero necesita certeza.

**Fricciones actuales:**

- El ID se describe como inmutable, pero su función práctica debe aparecer en el momento de uso.
- El estado de verificación debe ser persistente y recuperable si se interrumpe.

**Oportunidades:**

- Pantalla de éxito con ID copiable, QR o enlace de invitación y explicación breve.
- Recuperación de registro sin reiniciar todo el flujo.
- Confirmación visible de sesión activa y dispositivo actual.

## Etapa 3 — Encontrar un contacto

**Qué hace:** usa búsqueda o agrega un contacto por ID.

**Qué piensa:** “¿Busco por nombre, correo o código?”

**Qué siente:** urgencia práctica.

**Fricciones actuales:**

- En escritorio aparecen acciones “+ ID” y “+ Canal”; en móvil deben competir con el objetivo principal de conversar.
- El estado vacío puede no explicar cómo empezar.

**Oportunidades:**

- CTA principal “Nuevo chat” con opciones de búsqueda e ID.
- Estado vacío guiado: “Agrega un contacto o comparte tu ID”.
- Confirmación del contacto antes de abrir la conversación.

## Etapa 4 — Conversación

**Qué hace:** lee historial, escribe, adjunta contenido o inicia llamada.

**Qué piensa:** “¿Se envió? ¿Lo vio? ¿Puedo reintentar si pierdo conexión?”

**Qué siente:** concentración; frustración si el estado no es claro.

**Fricciones actuales:**

- El diseño de escritorio es limpio, pero concentra muchas capacidades en el mismo workspace.
- Texto, archivos, audio, llamadas y canales requieren estados coherentes.

**Oportunidades:**

- Estados de mensaje uniformes: pendiente, enviando, enviado, entregado, fallido y reintentar.
- Composer móvil con acciones progresivas para no saturar la pantalla.
- Respuesta visible cuando el mensaje queda en cola offline.

## Etapa 5 — Continuidad y notificaciones

**Qué hace:** cambia de web a Android, recibe aviso y vuelve a la conversación.

**Qué piensa:** “¿Dónde debo responder? ¿La notificación abre el chat correcto?”

**Qué siente:** confianza si la continuidad funciona; desconexión si abre otra experiencia.

**Fricciones actuales:**

- Android abre el panel web; el widget no es un cliente de chat completo.
- Configurar URL, iniciar sesión y activar notificaciones son pasos separados.

**Oportunidades:**

- Deep link desde notificación al contacto o canal exacto.
- Estado de sesión compartido y explicación de dónde se gestionan las conversaciones.
- Evolución gradual: companion estable primero; cliente nativo solo cuando exista demanda comprobada.

## Etapa 6 — Resultado

**Éxito:** el usuario encuentra al contacto, envía el mensaje y entiende la respuesta.

**Fracaso:** abandona al no saber cómo agregar un contacto, qué significa el ID o dónde responder desde Android.

## Journey B2B resumido

1. Administrador crea una instancia y define marca.
2. Configura roles, módulos y políticas.
3. Invita usuarios con un flujo guiado.
4. Usuarios llegan a una experiencia personal sin ver administración innecesaria.
5. Administrador consulta actividad, soporte y configuración desde un área separada.
