# PROMPTS.md · Fase 2 (rama `mejora-ia`)

Mejoras de AvisosCampus hechas con ayuda de IA, sin romper MVVM + Repository.

> **Nota:** la guía pide el agente de **Gemini** en Android Studio. En esta fase usé **Claude** (Anthropic) como asistente de IA. Le pedí lo mismo que le habría pedido a Gemini (abajo), y revisé, probé y ajusté todo lo que generó.

## Prompt general

```
Eres un asistente de Android (Kotlin + Jetpack Compose). Trabaja sobre mi app AvisosCampus,
rama mejora-ia. Usa MVVM + Repository: el ViewModel decide que avisar, lo registra en
AvisosRepository y emite un evento (SharedFlow); la pantalla, que si tiene Context, llama a
Notificador.mostrar(). Los BroadcastReceiver se registran con DisposableEffect y se quitan
en onDispose.

Quiero 3 mejoras, una por commit:
1. Dos canales: "Urgentes" (IMPORTANCE_HIGH, emergente) y "Avisos"; el recordatorio usa Urgentes.
2. Texto largo con BigTextStyle al expandir la notificacion.
3. Receptor del cargador (ACTION_POWER_CONNECTED / DISCONNECTED) con su propio switch.

Reglas: nada de Context, NotificationManager ni BroadcastReceiver en el ViewModel; todo
receptor se quita en onDispose; PendingIntent con FLAG_IMMUTABLE. Dime que archivo cambia
en cada mejora y por que.
```

| Prompt que escribí | Qué respondió la IA | Qué cambié o descarté | Por qué |
|---|---|---|---|
| «Agrega un canal Urgentes con IMPORTANCE_HIGH y que el recordatorio lo use.» | Segundo canal en `crearCanal` (`createNotificationChannels`), parámetro `urgente` en `mostrar()` y un `EventoAviso(aviso, urgente)` que emite el ViewModel. | Revisé que la decisión de **qué es urgente** quedara en el ViewModel y no en el `Notificador`, y que se use `PRIORITY_HIGH` para Android 7 o menos. Lo probé: el recordatorio sale emergente y "Mostrar aviso" no. | El ViewModel decide (lógica de la app) y el Notificador solo habla con el sistema. Así el ViewModel sigue sin `Context`. |
| «Muestra el texto completo de la notificación al expandirla con BigTextStyle.» | `setStyle(NotificationCompat.BigTextStyle().bigText(...))`, con el texto más el **origen y la hora** del aviso. | Lo acepté y lo probé expandiendo la notificación en el panel. | Los textos son cortos: si solo se repetía `aviso.texto`, al expandir no se veía nada nuevo. Con el origen y la hora la vista expandida sí aporta. |
| «Agrega un receptor del cargador (POWER_CONNECTED/DISCONNECTED) con su propio switch, igual que el del modo avión.» | `CargadorReceiver`, un segundo switch, `Origen.CARGADOR` con su color en el historial y el registro con `DisposableEffect` + `RECEIVER_NOT_EXPORTED`. | Revisé que **no** se declarara en el Manifest y que se quite en `onDispose`. Lo probé con el cargador del emulador (Extended controls → Battery). | Desde Android 8 los anuncios implícitos no llegan a receptores del Manifest, y además solo debe escuchar mientras el switch está activo. Quitarlo en `onDispose` evita fugas de memoria. |

## Revisión del código generado

- El ViewModel no usa `Context`, `NotificationManager` ni `BroadcastReceiver`. Solo usa StateFlow, SharedFlow y el Repository.
- Los dos receptores (modo avión y cargador) se registran con `RECEIVER_NOT_EXPORTED` y se quitan en `onDispose`.
- El `PendingIntent` usa `FLAG_IMMUTABLE`.
- `onReceive` sigue siendo corto: solo pasa un `Boolean`.
