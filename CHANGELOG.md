# Changelog

Todos los cambios notables de este proyecto se documentan en este archivo.

El formato sigue [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/)
y el proyecto adopta [Versionado Semántico](https://semver.org/lang/es/).

## [1.1.0] - 2026-12-25

### Flappy Bird
- La velocidad ya no depende de la pantalla: en un móvil de 120 Hz iba el doble de rápido.
- El pájaro no puede pasar por encima de los tubos, y los tubos llegan al borde en pantallas altas.
- Los tubos siguen a la vista al terminar la partida, y se guarda la mejor puntuación.

### Practica10
- El proyecto vuelve a compilar: había un ZIP dentro de `res/xml`.
- Un solo marcador por monumento. Antes se repetían: con 4 monumentos salían 10.
- Ya no pide permisos de ubicación, que no usaba.

### Practica9 y Practica10
- Si el servidor no responde o no encuentra el monumento, lo dice en pantalla. Antes no pasaba nada o se cerraba.
- `ControladorMonumento` sin código repetido.

### Otras prácticas
- Practica5: «Recuérdame» recuerda el correo de verdad. La contraseña no se guarda.
- Practica6: la flecha de volver de los ajustes funciona.
- Practica7: los aviones guardados aparecen al abrir la aplicación, y una dirección en blanco ya no la cierra.

## [1.0.0] - 2024-01-24

### Añadido
- Coleccion de proyectos y practicas de Android Studio en Java.
- Practicas numeradas y un juego tipo Flappy Bird, cada uno en su propia carpeta.
- README, .gitignore de Android y licencia MIT.

[1.1.0]: https://github.com/Mayky23/AndroidStudioProjects/releases/tag/v1.1.0
[1.0.0]: https://github.com/Mayky23/AndroidStudioProjects/releases/tag/v1.0.0
