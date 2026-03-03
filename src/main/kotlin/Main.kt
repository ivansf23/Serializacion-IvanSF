import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import kotlinx.coroutines.runBlocking

fun main() = runBlocking {
    val cliente = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }


    val miApiKey = "6c8349528e319a6c7a6782069b4fe5d2"

    val nombresLigas = mapOf(
        "140" to "La Liga (España)",
        "39"  to "Premier League (Inglaterra)",
        "135" to "Serie A (Italia)",
        "78"  to "Bundesliga (Alemania)",
        "61"  to "Ligue 1 (Francia)",
        "94"  to "Primeira Liga (Portugal)"
    )

    println("=== ⚽ BUSCADOR DE FÚTBOL PRO 2024 ⚽ ===")

    var continuar = true
    while (continuar) {
        println("\n¿Qué deseas hacer?")
        println("1. Buscar por País")
        println("2. Buscar por ID de Liga")
        println("3. Buscar por Nombre de equipo")
        println("4. Ver lista de IDs de ligas populares")
        println("0. Salir")
        print("\nSelecciona una opción: ")

        val opcion = readLine() ?: ""
        val parametros = mutableMapOf<String, String>()

        when (opcion) {
            "1" -> {
                print("Introduce el PAÍS (ej: Spain): ")
                parametros["country"] = readLine() ?: "Spain"
            }
            "2" -> {
                print("Introduce el ID de la LIGA: ")
                val idLiga = readLine() ?: "140"
                parametros["league"] = idLiga
                parametros["season"] = "2024"

                val nombreLiga = nombresLigas[idLiga] ?: "Liga ID $idLiga"
                println("\n📡 Cargando equipos de: $nombreLiga...")
            }
            "3" -> {
                print("Introduce el NOMBRE del equipo: ")
                parametros["search"] = readLine() ?: ""
            }
            "4" -> {
                println("\n--- 🏆 LIGAS POPULARES ---")
                nombresLigas.forEach { (id, nombre) ->
                    println("ID: ${id.padEnd(5)} | Nombre: $nombre")
                }
                continue
            }
            "0" -> {
                continuar = false
                continue
            }
            else -> {
                println("❌ Opción no válida.")
                continue
            }
        }

        try {
            val respuesta: RespuestaFutbol = cliente.get("https://v3.football.api-sports.io/teams") {
                header("x-apisports-key", miApiKey)
                parametros.forEach { (k, v) -> parameter(k, v) }
            }.body()

            if (respuesta.response.isEmpty()) {
                println("\n⚠️ No se encontraron resultados.")
            } else {
                println("\n✅ RESULTADOS ENCONTRADOS: ${respuesta.response.size}")
                println("-".repeat(70))
                println("${"ID".padEnd(8)} | ${"EQUIPO".padEnd(25)} | ${"ESTADIO"}")
                println("-".repeat(70))

                respuesta.response.forEach { item ->
                    val e = item.detalleEquipo
                    val v = item.estadio

                    // Formato nombreLimpio usando padEnd para alinear columnas
                    val idStr = e.id.toString().padEnd(8)
                    val nombreLimpio = e.name.padEnd(25)
                    val estadioNombre = v?.name ?: "N/A"

                    println("$idStr | $nombreLimpio | $estadioNombre")
                }
                println("-".repeat(70))
            }
        } catch (e: Exception) {
            println("❌ Error: ${e.message}")
        }
    }
    cliente.close()
    println("¡Gracias por usar el buscador!")
}