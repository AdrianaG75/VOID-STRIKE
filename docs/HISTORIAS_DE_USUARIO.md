# Historias de usuario — VOID STRIKE

Proyecto Android 2D desarrollado en Kotlin y Jetpack Compose. Paleta: negro predominante, amarillo principal y rojo como acento.

## Seguimiento en GitHub
- HU-01: Estructura Android Kotlin — [Incidencia #1](https://github.com/AdrianaG75/VOID-STRIKE/issues/1) — compilación CI confirmada; falta validación en Android Studio/dispositivo.
- HU-02: Identidad visual negro y amarillo — [Incidencia #2](https://github.com/AdrianaG75/VOID-STRIKE/issues/2) — COMPLETADA.
- HU-03: Escenario espacial con estrellas — [Incidencia #3](https://github.com/AdrianaG75/VOID-STRIKE/issues/3) — desplazamiento implementado; falta parallax multicapa.
- HU-04: Nave protagonista original — [Incidencia #4](https://github.com/AdrianaG75/VOID-STRIKE/issues/4) — controles táctiles implementados; falta animación completa de daño/propulsión.
- HU-05: Enemigos rediseñados — [Incidencia #5](https://github.com/AdrianaG75/VOID-STRIKE/issues/5) — COMPLETADA.
- HU-06: Disparos y combate — [Incidencia #6](https://github.com/AdrianaG75/VOID-STRIKE/issues/6) — combate y colisiones implementados; faltan animaciones visuales de explosión.
- HU-07: Campaña de 50 niveles — [Incidencia #7](https://github.com/AdrianaG75/VOID-STRIKE/issues/7) — COMPLETADA.
- HU-08: Desbloqueo y selección de niveles — [Incidencia #8](https://github.com/AdrianaG75/VOID-STRIKE/issues/8) — COMPLETADA.
- HU-09: Jefes y desafíos especiales — [Incidencia #9](https://github.com/AdrianaG75/VOID-STRIKE/issues/9) — COMPLETADA.
- HU-10: Sonido y música — [Incidencia #10](https://github.com/AdrianaG75/VOID-STRIKE/issues/10) — COMPLETADA.
- HU-11: Guardado de progreso — [Incidencia #11](https://github.com/AdrianaG75/VOID-STRIKE/issues/11) — guardado conectado; falta prueba manual de persistencia en dispositivo.
- HU-12: Pruebas y entrega Android — [Incidencia #12](https://github.com/AdrianaG75/VOID-STRIKE/issues/12) — APK debug compilado y artefacto publicado; falta prueba en emulador/teléfono.

## Implementación
- Nave vectorial con arrastre táctil y controles laterales.
- Disparo automático/manual, enemigos con tres siluetas, movimiento y resistencia variables.
- Disparos hostiles, detección de colisiones y vidas.
- Jefes cada cinco niveles, barra de energía y ataque en abanico con fase más intensa.
- Dificultad progresiva para los 50 niveles.
- DataStore Preferences para conservar el último nivel desbloqueado.
- Secuencia musical electrónica y efectos sintetizados.

## Criterio de cierre
Una tarea se marca como completada solo cuando existe implementación real. Una historia se cierra cuando sus tareas están implementadas; las pruebas físicas se mantienen abiertas hasta ejecutarlas y documentarlas.
