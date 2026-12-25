# Android Studio Projects

![License](https://img.shields.io/badge/license-MIT-green)
![Java](https://img.shields.io/badge/Java-007396?logo=openjdk&logoColor=white)
![Android](https://img.shields.io/badge/Android-Studio-3DDC84?logo=androidstudio&logoColor=white)
![Version](https://img.shields.io/badge/version-1.1-blue)

Colección de **proyectos y prácticas de Android Studio** realizados con Java durante el aprendizaje del desarrollo de aplicaciones Android.

## Contenido

Cada carpeta es un proyecto de Android Studio independiente, con su propia configuración de Gradle.

| Carpeta | Qué es | Qué practica |
| --- | --- | --- |
| `Practica2` | Pantalla de una calculadora (solo el diseño) | `TableLayout` |
| `Practica5` | Inicio de sesión con «Recuérdame» | Eventos y `SharedPreferences` |
| `Practica5_2` | Lista de aviones | `RecyclerView` y adaptadores |
| `Practica6` | Pantalla de ajustes | `PreferenceFragmentCompat` |
| `Practica7` | Hangar de aviones con foto | SQLite y Picasso |
| `Practica9` | Buscador de monumentos por ID | API en PHP con Volley |
| `Practica10` | Mapa de monumentos | OpenStreetMap con osmdroid |
| `FlappyBird` | Juego tipo Flappy Bird | libGDX |

## Uso

Abre la carpeta del proyecto que quieras en **Android Studio** (`File > Open`) y deja que Gradle sincronice las dependencias antes de compilar o ejecutar en un emulador o dispositivo.

- **Practica5**: para entrar, `correo@correo.com` y contraseña `123`. Es un ejemplo: no hay ninguna cuenta detrás.
- **Practica9 y Practica10**: necesitan un servidor con la API de monumentos. Cambia su dirección en `Utilidades.java` (`URLSERVIDOR`). El servidor no está en este repositorio.

---

## Licencia

El código se distribuye bajo licencia [MIT](LICENSE). Las imágenes de `FlappyBird/assets` imitan las del juego original de Dong Nguyen y no entran en esa licencia.

© 2026 Miguel Ángel Roldán de Haro ([Mayky23](https://github.com/Mayky23)).
