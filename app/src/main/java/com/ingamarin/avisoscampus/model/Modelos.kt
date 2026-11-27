package com.ingamarin.avisoscampus.model

/** [E] De donde salio el aviso. */
enum class Origen(val texto: String) {
    BOTON("Botón"),
    RECORDATORIO("Recordatorio"),
    MODO_AVION("Modo avión"),
    CARGADOR("Cargador") // [Fase 2]
}

/** [E] Un aviso del historial (y de la notificacion). */
data class Aviso(
    val id: Int,
    val titulo: String,
    val texto: String,
    val origen: Origen,
    val hora: String
)

/** [E] Estado del permiso POST_NOTIFICATIONS. */
sealed interface PermisoUi {
    data object SinPedir : PermisoUi
    data object Concedido : PermisoUi
    data object Denegado : PermisoUi
}
