package gym

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
internal data class Credentials(val email: String, val password: String)

@Serializable
internal data class Session(val accessToken: String)

@Serializable
internal data class Routine(val id: String, val name: String, val days: List<TrainingDay>)

@Serializable
internal data class TrainingDay(val name: String, val exercises: List<Exercise>)

@Serializable
internal data class Exercise(val name: String, val sets: Int, val minRepetitions: Int, val maxRepetitions: Int)

internal class GymApi {
    private val client = HttpClient {
        expectSuccess = true
        followRedirects = false
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    suspend fun login(base: String, email: String, password: String): Session =
        client.post("$base/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(Credentials(email, password))
        }.body()

    suspend fun routines(base: String, session: Session): List<Routine> =
        client.get("$base/workout-plans") {
            bearerAuth(session.accessToken)
        }.body()

    fun close() = client.close()
}
