import kotlinx.serialization.*

@Serializable
data class RespuestaFutbol(
    val response: List<ContenedorEquipo>
)

@Serializable
data class ContenedorEquipo(
    @SerialName("team") val detalleEquipo: Equipo,
    @SerialName("venue") val estadio: Estadio? = null
)

@Serializable
data class Equipo(
    val id: Int,
    val name: String,
    val country: String
)

@Serializable
data class Estadio(
    val name: String? = null,
    val city: String? = null,
    val capacity: Int? = null
)