# Holocrón Galáctico

App Android en **Kotlin + Jetpack Compose + MVVM** que consume **SWAPI** (`https://swapi.dev/api/`).
Taller práctico final de Programación para Dispositivos Móviles (Universidad de Caldas).

- **API usada:** `swapi.dev` (no se usó el espejo). Para cambiar al espejo, se edita una sola línea: `BASE_URL` en [RetrofitClient.kt](app/src/main/java/com/sebastianllano/holocron/data/remote/RetrofitClient.kt).
- **Sin persistencia local:** no se usa Room. Los datos viven en memoria, dentro de cada `ViewModel`.
- **Bonus elegido:** Opción C, pruebas unitarias del ViewModel con `FakeRepository`. Ver [ANALISIS.md](ANALISIS.md).

## Pantallas

| # | Pantalla | Endpoints | Captura |
|---|---|---|---|
| 1 | Home | — | ![Home](screenshots/01_home.jpeg) |
| 2 | Lista de personajes (búsqueda + "Cargar más") | `people/?page={n}`, `people/?search={texto}` | ![Personajes](screenshots/02_personajes.jpeg) |
| 3 | Detalle de personaje | `people/{id}/` + `planets/{id}/` + `films/{id}/` en paralelo | ![Detalle](screenshots/03_detalle.jpeg) |
| 4 | Películas (orden por episodio) | `films/` | ![Películas](screenshots/04_peliculas.jpeg) |

Cada pantalla con red muestra `Loading`, `Success` y `Error` (con "Reintentar"). La lista de personajes también tiene el estado `Empty`.

## Video

Recorrido de la app (máx. 3 min): Home → Personajes → buscar → Cargar más → Detalle → Volver → Películas → modo avión → Reintentar.

[Ver video](video/recorrido.mp4)

## Arquitectura

```
ui (Screens + ViewModels + UiState)  ──▶  data (Repository ─▶ ApiService/DTOs + Mappers)  ──▶  swapi.dev
```

- `data/` nunca importa nada de `ui/`.
- Los Composables no llaman a Retrofit ni al Repository: solo observan un `StateFlow` y envían eventos.
- `AppContainer` (en `di/`) crea `RetrofitClient → ApiService → Repository` una sola vez. `HolocronApp` lo instancia.
- Los ViewModels dependen de la interfaz `StarWarsDataSource`. Así se puede sustituir el repositorio por uno falso en las pruebas.

## Cómo ejecutar

1. Abrir la carpeta `Holocron/` en Android Studio y sincronizar Gradle.
2. Ejecutar en un emulador o dispositivo con internet (minSdk 26).
3. Pruebas unitarias: `./gradlew testDebugUnitTest`. Son 9 pruebas: 3 de mappers y 6 de ViewModels.

---

## Contrato de la API

Datos **observados** consultando la API en vivo el 2 de diciembre de 2026.

### 1. Campos de `people` que usa la app

| Campo JSON | Tipo en el JSON (valores reales) | Tipo en el modelo de dominio | Dónde se limpia |
|---|---|---|---|
| `name` | String (`"Luke Skywalker"`) | `String` (`nombre`) | — |
| `height` | String (`"172"`, `"180"`, a veces `"unknown"`) | `Int?` (`alturaCm`) | `aIntONull()` en el mapper |
| `mass` | String (`"77"`, `"unknown"` en Tarkin, `"1,358"` en Jabba) | `Double?` (`masaKg`) | `aDoubleONull()`: quita la coma y convierte `"unknown"` en `null` |
| `birth_year` | String (`"19BBY"`, `"unknown"` en Sly Moore) | `String` (`anioNacimiento`) | La UI muestra "Desconocido" |
| `gender` | String (`"male"`, `"female"`, `"n/a"`) | `String` (`genero`) | La UI lo traduce al español |
| `homeworld` | String, URL completa (`"https://swapi.dev/api/planets/1/"`) | `String` (`planetaNatal`, nombre del planeta) | El Repository extrae el id con `idDesdeUrl()` y pide `planets/{id}/` |
| `films` | Lista de String, URLs (4 en Luke) | `List<String>` (títulos) | El Repository pide cada `films/{id}/` en paralelo |
| `url` | String (`"https://swapi.dev/api/people/1/"`) | `Int` (`id`) | `idDesdeUrl()`. El JSON **no** trae un campo `id` |

### 2. `people/?page=9` y la paginación

Respuesta observada: `{"count":82,"next":null,"previous":"https://swapi.dev/api/people/?page=8", ...}`.
`next` es `null`, así que la página 9 es la última. En el mapper, `hayMas = next != null`. Cuando `hayMas` es `false`, el botón "Cargar más" desaparece.
Pedir `people/?page=99` devuelve **HTTP 404** (`{"detail":"Not found."}`). Por eso no se adivinan páginas: se usa `next`.

### 3. `people/17/` y los ids

`people/17/` devuelve **HTTP 404** (`{"detail":"Not found."}`). Los ids **no son consecutivos**: el personaje en la posición 17 de la lista no tiene id 17.
Conclusión: el id **siempre** se extrae del campo `url` (`url.idDesdeUrl()`). Nunca se usa la posición en la lista.

### 4. Orden de las películas

`films/` devuelve 6 películas en este orden de `episode_id`: **4, 5, 6, 1, 2, 3** (orden de estreno).
La app las muestra ordenadas por episodio, de **1 a 6**. El orden se aplica en el Repository con `sortedBy { it.episodio }`, no en el Composable.

### Evidencias

| Caso | Captura |
|---|---|
| `people/17/` → 404 | ![people 17](screenshots/api_people_17.png) |
| `people/?search=xyz` → lista vacía | ![search xyz](screenshots/api_search_xyz.png) |
| `people/?page=9` → `next: null` | ![page 9](screenshots/api_people_page9.png) |
| `films/` → orden 4, 5, 6, 1, 2, 3 | ![films](screenshots/api_films.png) |


