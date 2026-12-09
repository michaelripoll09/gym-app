package gym

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import io.ktor.client.plugins.ResponseException
import io.ktor.http.HttpStatusCode
import io.ktor.http.URLProtocol
import io.ktor.http.Url
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun App(defaultServer: String) = MaterialTheme {
    val api = remember { GymApi() }
    DisposableEffect(api) { onDispose { api.close() } }
    val scope = rememberCoroutineScope()
    var server by remember { mutableStateOf(defaultServer) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var session by remember { mutableStateOf<Session?>(null) }
    var routines by remember { mutableStateOf<List<Routine>?>(null) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    fun load(signIn: Boolean) {
        val base = server.trim().trimEnd('/')
        val url = runCatching { Url(base) }.getOrNull()
        if (url == null || url.host.isBlank() ||
            !(base.startsWith("https://") && url.protocol == URLProtocol.HTTPS ||
                base.startsWith("http://") && url.protocol == URLProtocol.HTTP) ||
            !base.endsWith("/api/v1")
        ) {
            error = "Introduce una URL de servidor que termine en /api/v1."
            return
        }
        busy = true
        error = null
        scope.launch {
            try {
                val current = if (signIn) api.login(base, email.trim(), password) else checkNotNull(session)
                session = current
                password = ""
                routines = api.routines(base, current)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: ResponseException) {
                error = when (failure.response.status) {
                    HttpStatusCode.Unauthorized -> {
                        val hadSession = session != null
                        session = null
                        routines = null
                        if (hadSession) "La sesión venció. Vuelve a iniciar sesión."
                        else "El servidor rechazó el inicio de sesión."
                    }
                    else -> "El servidor respondió con un error (${failure.response.status.value})."
                }
            } catch (_: Exception) {
                error = "No se pudo leer la respuesta. Revisa la dirección y la conexión."
            } finally {
                busy = false
            }
        }
    }

    Surface(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().safeDrawingPadding().imePadding(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Text("Mis rutinas", style = MaterialTheme.typography.headlineMedium) }
            if (session == null) {
                item {
                    OutlinedTextField(server, { server = it }, Modifier.fillMaxWidth(),
                        label = { Text("Servidor") }, enabled = !busy, singleLine = true)
                }
                item {
                    OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(),
                        label = { Text("Correo") }, enabled = !busy, singleLine = true)
                }
                item {
                    OutlinedTextField(password, { password = it }, Modifier.fillMaxWidth(),
                        label = { Text("Contraseña") }, enabled = !busy, singleLine = true,
                        visualTransformation = PasswordVisualTransformation())
                }
                item {
                    Button(onClick = { load(true) }, enabled = !busy && email.isNotBlank() && password.isNotEmpty()) {
                        Text("Iniciar sesión")
                    }
                }
            } else {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { load(false) }, enabled = !busy) { Text("Actualizar") }
                        TextButton(onClick = {
                            session = null
                            routines = null
                            error = null
                        }, enabled = !busy) { Text("Cerrar sesión") }
                    }
                }
            }
            if (busy) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            error?.let { message -> item { Text(message, color = MaterialTheme.colorScheme.error) } }
            val plans = routines
            if (plans != null && plans.isEmpty()) item { Text("Aún no tienes rutinas guardadas.") }
            items(plans.orEmpty(), key = { it.id }) { routine ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(routine.name, style = MaterialTheme.typography.titleLarge)
                        routine.days.forEach { day ->
                            Text(day.name, style = MaterialTheme.typography.titleMedium)
                            day.exercises.forEach { exercise ->
                                Text("${exercise.name} · ${exercise.sets} series · ${exercise.minRepetitions}–${exercise.maxRepetitions} repeticiones")
                            }
                        }
                    }
                }
            }
        }
    }
}
