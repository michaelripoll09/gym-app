# Prueba local de Gym App

Esta guía cubre el servidor Windows, la preparación de una cuenta con una rutina de ejemplo y su comprobación en el cliente de escritorio. El cliente se encuentra en la rama `feat/kmp-windows-ios`.

## Estado inicial

- Spring Boot usa el puerto `18080`. Si usas otro puerto, actualiza las URL de esta guía.
- PostgreSQL 18 usa una instancia independiente en `127.0.0.1:15432`. Spring Boot ejecuta las migraciones de Flyway.
- El backend se compiló con JDK 21. El cliente de Windows se compiló con JDK 17 y Gradle 8.12.
- Se verificaron el inicio de sesión y la lectura de una rutina mediante la API desde Windows con una cuenta temporal que se eliminó después. Safari en el iPhone mostró `{"status":"ok"}` en la red local. Queda pendiente comprobar la rutina en la interfaz de escritorio y probar el cliente iOS.

## Pasos de la prueba

1. **Comprobar el servidor.** En PowerShell ejecuta `Invoke-RestMethod http://localhost:18080/api/v1/health`. Debe devolver `status: ok`. Si el PC se reinició, hay que volver a arrancar los procesos de PostgreSQL y Spring Boot. Esta configuración no tiene arranque automático.
2. **Preparar la cuenta local.** Elige el correo y registra la cuenta contra la API local con `POST /api/v1/auth/register`. Introduce una contraseña de uso local mediante un formulario o una entrada segura en el equipo. El cliente de escritorio de esta rama solo ofrece inicio de sesión. La base es independiente de cualquier servidor anterior.
3. **Preparar la rutina.** Guarda un perfil de entrenamiento para la cuenta. Revisa el [catálogo previsto por el proyecto](../docs/Exercise_Catalog_Documentation.md) y publica un subconjunto revisado de ejercicios compatibles con el perfil. Luego adopta el plan curado mediante `POST /api/v1/curated-plans/{planId}/adopt`, o crea un plan explícito con `POST /api/v1/workout-plans`. Identifica la rutina como dato de prueba. Un catálogo libre aporta ejercicios, mientras que las rutinas personales requieren acceso a su origen o una copia.
4. **Verificar Windows.** Abre el cliente siguiendo el [README multiplataforma](README.md). En **Servidor** escribe `http://localhost:18080/api/v1`. Inicia sesión, abre **Mis rutinas** y comprueba el nombre, los días y los ejercicios de la rutina. Pulsa **Actualizar** para verificar que la lista se vuelve a cargar desde el servidor.
5. **Verificar iPhone.** En la misma red privada, abre en Safari `http://<IP-del-PC>:18080/api/v1/health`. Utiliza `ipconfig` en Windows si la dirección cambió. El cliente iOS se compila en macOS con Xcode. Cuando esté instalado, concede acceso a la red local y usa como servidor la misma dirección, omitiendo `/health`.

Para las pruebas en la red privada se usa HTTP. Mantén PostgreSQL en la interfaz local y reserva HTTPS para conexiones fuera del entorno de prueba. Guarda las credenciales fuera del repositorio.
