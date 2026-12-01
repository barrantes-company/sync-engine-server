# SYNC ENGINE — Jobs-to-be-Done

## Alcance del análisis

Este documento analiza el producto actual como una plataforma de mensajería para público general, con una línea B2B configurable para instituciones y empresas. Se basa en la interfaz existente, el flujo web, el companion Android y la documentación del MVP. No sustituye entrevistas ni pruebas con usuarios reales.

## Segmentos prioritarios

### Persona A — Usuario general

- **Rol:** persona que quiere conversar con sus contactos.
- **Nivel técnico:** básico o intermedio.
- **Dispositivo:** móvil Android y navegador móvil; escritorio como segundo contexto.
- **Necesidad principal:** encontrar un contacto, enviar mensajes y saber si fueron entregados.
- **Riesgo si falla:** pierde una conversación, no sabe si el mensaje salió o abandona el producto.

### Persona B — Administrador institucional

- **Rol:** responsable de implantar mensajería para una institución o equipo.
- **Nivel técnico:** intermedio o avanzado.
- **Dispositivo:** escritorio para administración; móvil para supervisión.
- **Necesidad principal:** configurar identidad, usuarios, canales, permisos y políticas sin mezclarlo con la experiencia personal.
- **Riesgo si falla:** exposición de información, configuración incorrecta o baja adopción.

### Persona C — Usuario de una instancia personalizada

- **Rol:** miembro de una empresa o institución que usa una versión con marca y reglas propias.
- **Nivel técnico:** variable.
- **Dispositivo:** mixto.
- **Necesidad principal:** chatear dentro del espacio correcto y reconocer rápidamente quién administra la instancia.
- **Riesgo si falla:** confusión entre espacios, mensajes enviados al destino equivocado o soporte excesivo.

## Job principal

> Cuando necesito comunicarme con un contacto desde el móvil o el navegador, quiero abrir la conversación correcta, enviar un mensaje y confirmar su estado sin aprender una herramienta compleja, para mantener la coordinación sin incertidumbre.

## Job B2B

> Cuando una organización necesita una mensajería con identidad y reglas propias, quiero configurar usuarios, espacios, permisos y marca desde un panel administrable, para ofrecer comunicación controlada sin crear una experiencia distinta desde cero.

## Solución actual observada

- La web ofrece autenticación, chats, contactos, canales, llamadas, archivos, perfil y ajustes.
- La interfaz de escritorio usa un rail lateral y una columna de conversaciones.
- En móvil se presenta una lista de chats y una llamada a abrir el workspace.
- Android funciona principalmente como companion: configuración del widget, contadores y notificaciones; la mensajería se abre en el navegador.

## Problemas y oportunidades

1. **Promesa de producto amplia:** “mensajería privada + workspace” puede ser confusa para una persona que solo quiere chatear.
2. **Primer contacto:** el registro incluye correo, verificación y generación de un ID; debe explicar el valor de cada paso.
3. **Descubrimiento:** “+ ID”, “+ Canal”, “Edición” y “Perfil” requieren aprendizaje. En público general deben priorizarse acciones frecuentes y ocultar administración avanzada.
4. **Continuidad Android-web:** abrir el navegador desde Android rompe la expectativa de una app de chat. El producto debe comunicar explícitamente que Android es un companion o evolucionar hacia un cliente nativo.
5. **Escalabilidad B2B:** marca, navegación, permisos y funciones deben configurarse por instancia sin duplicar pantallas ni crear forks visuales.

## Resultados de éxito

- Primer mensaje enviado en menos de 2 minutos después de verificar la cuenta.
- Usuario encuentra un contacto sin conocer previamente toda la navegación.
- Estado del mensaje entendible sin consultar documentación.
- Una institución puede aplicar marca, módulos y roles sin alterar el flujo personal.
- Menos consultas de soporte sobre URL del servidor, ID de contacto, sesión y notificaciones.
