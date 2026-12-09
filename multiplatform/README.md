# Gym App para Windows e iOS

Prototipo independiente con Kotlin Multiplatform y Compose. Usa una cuenta existente y muestra las rutinas guardadas, con sus días, ejercicios, series y repeticiones. La sesión se mantiene en memoria mientras la app está abierta.

## Windows

Instala JDK 17 y Gradle 8.12. Desde esta carpeta ejecuta `gradle run`. Si la API está en el mismo equipo, conserva `http://localhost:8080/api/v1`.

## iOS

En macOS, instala Xcode, JDK 17, Gradle 8.12 y XcodeGen. Ejecuta `cd iosApp`, `xcodegen generate` y `open GymApp.xcodeproj`. Si Xcode no encuentra Gradle, define `GYM_GRADLE` con la ruta absoluta al ejecutable en Build Settings. Ejecuta el esquema GymApp en un simulador o asigna tu equipo de firma para un iPhone.

Usa una URL HTTPS o el nombre local del PC, por ejemplo `http://gym-pc.local:8080/api/v1`, si ese nombre resuelve en tu red. En iPhone, concede el permiso de red local. Para un servicio fuera de tu red, usa HTTPS.

## PC como servidor

Sigue el README raíz para levantar PostgreSQL y Spring Boot (el backend usa JDK 21). Mantén el PC encendido, con una dirección local estable y con copia de respaldo de PostgreSQL. En el archivo Compose local cambia la publicación de PostgreSQL a `127.0.0.1:5432:5432` para conservar el acceso desde Spring Boot en el mismo PC. Permite el acceso al puerto 8080 solo en la red privada de prueba. Evita abrir PostgreSQL o la API de desarrollo en el router. Usa HTTP únicamente en una red de prueba de confianza.
