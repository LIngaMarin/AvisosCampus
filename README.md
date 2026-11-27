# AvisosCampus

**Alumno:** Lucas Inga Marín · **Curso:** Programación en Móviles · Tecsup · **Docente:** Juan José León Suiyon

App Android en Kotlin + Jetpack Compose + Material 3 que trabaja con **notificaciones locales** y escucha al celular con un **BroadcastReceiver**:

- **Mostrar aviso:** un botón muestra una notificación. Al tocarla se abre la app.
- **Recordatorio:** programa un aviso a los 10 s, con cuenta regresiva y opción de cancelar (corrutinas).
- **Modo avión:** avisa cuando se activa o desactiva el modo avión.
- **Historial:** todo queda registrado, con su origen y hora.
- **Permiso denegado:** si se niega el permiso, la app no se cae y ofrece abrir los ajustes.

Usa solo datos ficticios y no necesita internet.

## Estructura de paquetes

```
com.ingamarin.avisoscampus/
├── AvisosApp.kt                 Application: crea el canal "Avisos" al iniciar
├── MainActivity.kt
├── model/
│   └── Modelos.kt               Aviso, Origen, PermisoUi
├── data/
│   └── AvisosRepository.kt      interface + AvisosRepositoryMemoria (historial)
├── notificacion/
│   └── Notificador.kt           canal, permiso, PendingIntent y mostrar()
├── receiver/
│   └── ModoAvionReceiver.kt     BroadcastReceiver del modo avión
├── viewmodel/
│   ├── AvisosViewModel.kt       permiso, avisos, recordatorio, escucha y mensaje
│   └── AvisosViewModelFactory.kt
└── ui/
    ├── PantallaAvisos.kt        tarjetas, permiso, DisposableEffect del receptor
    ├── HistorialAvisos.kt       lista de avisos (no conoce el ViewModel)
    └── theme/
```

## Diagrama MVVM

```
View (PantallaAvisos)
  | eventos: botones, switch                ^ collectAsState()
  v                                         |
ViewModel (AvisosViewModel) --- StateFlow (avisos, permiso, faltan, escuchandoAvion, mensaje) --->
  | registra el aviso          | emite: eventos (SharedFlow<Aviso>)
  v                            v
AvisosRepository (interface)   View recibe el evento y llama a
  -> AvisosRepositoryMemoria   Notificador.mostrar(context, aviso)
```

**Idea clave:** el ViewModel **decide** qué avisar, lo anota en el Repository y **emite un evento**. La pantalla, que sí tiene `Context`, recibe ese evento y llama al `Notificador`. Por eso el ViewModel no usa `Context`, `NotificationManager` ni `BroadcastReceiver`, y se puede probar sin Android.

## Capturas

| Notificación en el panel | Recordatorio (cuenta regresiva) | Modo avión |
|---|---|---|
| ![Notificación](capturas/notificacion.png) | ![Recordatorio](capturas/recordatorio.png) | ![Modo avión](capturas/modo-avion.png) |

| Historial | Permiso denegado |
|---|---|
| ![Historial](capturas/historial.png) | ![Permiso denegado](capturas/permiso-denegado.png) |

## Pruebas de aceptación (emulador Pixel 7, Android 13+)

| Prueba | Resultado |
|---|---|
| Ajustes → Apps → AvisosCampus → Notificaciones | Existe el canal **Avisos** ✔ |
| Pulsar Permitir notificaciones | Aparece el cuadro de Android y la etiqueta cambia ✔ |
| Pulsar Mostrar aviso | Aparece la notificación **Tarea lista** ✔ |
| Pulsar Mostrar aviso dos veces | Aparecen dos notificaciones distintas (id distinto) ✔ |
| Tocar la notificación | Se abre la app y la notificación desaparece ✔ |
| Recordar en 10 s | Cuenta regresiva y aviso al llegar a 0 ✔ |
| Recordar y minimizar la app | El aviso llega igual ✔ |
| Recordar y cancelar | No llega ningún aviso ✔ |
| Switch activado y cambiar el modo avión | Aviso **Activado** y luego **Desactivado** ✔ |
| Switch desactivado y cambiar el modo avión | No hay aviso ✔ |
| Permiso denegado y Mostrar aviso | Mensaje de error, aviso en el historial y la app no se cierra ✔ |
| Rotar la pantalla durante el recordatorio | La cuenta regresiva continúa ✔ |
| Revisar el código | No hay `Context` en `viewmodel/` y el receptor se quita en `onDispose` ✔ |

## Para pensar

1. **¿Por qué una notificación necesita un canal y un permiso? ¿Qué pasa si falta cada uno?**
   - **El canal** (Android 8+) agrupa las notificaciones por tipo y deja que el **usuario** decida su importancia, sonido o si las apaga, desde Ajustes. Si no existe el canal, en Android 8+ la notificación **no se muestra**: el sistema la descarta y solo deja un aviso en Logcat.
   - **El permiso** `POST_NOTIFICATIONS` (Android 13+) protege al usuario de apps que molestan: la app debe pedir permiso antes de notificar. Sin el permiso, `notify()` no muestra nada. Por eso `mostrar()` lo revisa antes y devuelve `false`, y la app avisa con un mensaje en vez de cerrarse.

2. **¿Por qué el ViewModel emite un evento y no muestra la notificación él mismo?**
   Para mostrar una notificación hace falta un `Context`, y el ViewModel no debe guardar uno: vive más que la Activity (sobrevive a la rotación) y podría provocar fugas de memoria. Además, así el ViewModel solo tiene lógica (qué avisar y registrarlo) y se puede probar sin Android. El `SharedFlow` sirve para eventos de **una sola vez**: la pantalla los recibe y llama al `Notificador`.

3. **¿Qué pasa si usas el mismo id en dos notificaciones?**
   La segunda **reemplaza** a la primera: en el panel se ve solo una, actualizada. Por eso se usa `aviso.id`, que es distinto para cada aviso, y al pulsar dos veces aparecen dos notificaciones. Usar el mismo id a propósito sirve para actualizar una notificación existente, como un progreso.

4. **¿Por qué `onReceive` debe ser corto y por qué hay que quitar el receptor al salir?**
   `onReceive` corre en el **hilo principal**. Si hace trabajo largo, congela la app y Android puede mostrar un ANR. Por eso solo lee el dato (`state`) y llama a la función que le pasaron. Hay que **quitar el receptor** (`unregisterReceiver` en `onDispose`) porque, si queda registrado, sigue guardando referencias a la pantalla y al ViewModel aunque ya no existan. Eso es una fuga de memoria, y además seguiría recibiendo anuncios y generando avisos cuando no debe.

5. **¿En qué casos usarías una notificación local y en cuáles una push de Firebase?**
   - **Local:** cuando el aviso lo genera **el mismo celular**, como un recordatorio o alarma, un cambio del celular (modo avión, cargador), el fin de una descarga o un temporizador. No necesita internet ni servidor.
   - **Push con Firebase Cloud Messaging:** cuando el aviso viene **de un servidor o de otra persona**, como un mensaje nuevo en un chat, una nota publicada por el docente, el cambio de estado de un pedido o una promoción. El servidor lo envía aunque la app esté cerrada.

## Ramas

- `main`: Fase 1 (10 commits, uno por paso).
- `mejora-ia`: Fase 2 (mejoras asistidas por IA + `PROMPTS.md`).
