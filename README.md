# VOID STRIKE

Juego arcade espacial 2D para Android, desarrollado en Kotlin con Jetpack Compose.

## Características implementadas
- Identidad visual negra, amarilla y roja.
- Fondo estelar animado.
- Nave vectorial controlable mediante arrastre táctil y botones.
- Disparo automático y botón de disparo manual.
- Enemigos con velocidades y resistencia variables, proyectiles enemigos y colisiones.
- 50 niveles con dificultad progresiva y objetivos escalables.
- Jefes en los niveles múltiplos de cinco, con barra de energía.
- Desbloqueo del siguiente nivel al ganar y selección de niveles disponibles.
- Guardado local del progreso con DataStore Preferences.
- Efectos de disparo, impacto, daño y victoria, más una secuencia electrónica sintetizada.

## Requisitos
- Android Studio
- JDK 17
- Android SDK 35

## Abrir el proyecto
1. Descarga el repositorio como ZIP desde GitHub y extrae la carpeta.
2. En Android Studio selecciona **Open** y elige la carpeta raíz, donde están `settings.gradle.kts` y `app/`.
3. Espera a que Gradle sincronice y selecciona un emulador o dispositivo Android.
4. Ejecuta la configuración `app`.

## Descargar el APK
Cuando el flujo **Android Kotlin build** termine correctamente:
1. Abre la pestaña **Actions** del repositorio.
2. Entra al último flujo exitoso.
3. Descarga el artefacto `void-strike-debug-apk`.
4. El archivo contiene `app-debug.apk`.

## Validación pendiente
La compilación automatizada está configurada y genera el APK como artefacto. Aún debe completarse una prueba manual de juego y persistencia en emulador/dispositivo antes de considerar la entrega final validada.
