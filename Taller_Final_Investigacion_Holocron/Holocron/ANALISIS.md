# Análisis — Experimentos y pruebas de robustez

Pruebas hechas en un Xiaomi POCO X7 con la app instalada desde Android Studio.

---

## E1 — Sin internet desde el inicio

- **(a) Qué esperaba:** con el modo avión activo, `obtenerPersonajes(1)` lanza `UnknownHostException` (una `IOException`). `safeCall` la convierte en `Result.failure`. El ViewModel emite `Error("Sin conexión. Revisa tu internet e inténtalo de nuevo.")` y se ve `ErrorView`. Al reactivar la red y pulsar "Reintentar", `reintentar()` repite la carga de la página 1 y la lista aparece.
- **(b) Qué pasó realmente:** con el modo avión activo, al entrar a Personajes salió el mensaje "Sin conexión. Revisa tu internet e inténtalo de nuevo." con el botón Reintentar, y la app no se cerró. Al quitar el modo avión el error se quedó en pantalla (no se recarga solo), y al pulsar Reintentar cargó la lista normal. Eso último se ve en el video.

  ![Sin internet](screenshots/e1_sin_internet.jpeg) ![Red activa, antes de reintentar](screenshots/e1_red_activa.jpeg)
- **(c) Bug y corrección:** ninguno.

## E2 — Se cae la red al paginar

- **(a) Qué esperaba:** `cargarMas()` falla y el estado sigue en `Success` con la misma lista, `cargandoMas = false` y `errorPaginacion` con el mensaje de conexión. Al final de la lista aparece el mensaje y el botón "Reintentar", que vuelve a llamar a `cargarMas()`. La app no pasa a error de pantalla completa. Esto también lo verifica la prueba `errorAlPaginar_conservaLaLista`.
- **(b) Qué pasó realmente:** con la primera página cargada activé el modo avión y pedí la página 2. En Logcat salió `GET people/?page=2` y enseguida `Fallo de red: UnknownHostException`. Los 10 personajes siguieron en pantalla y al final de la lista apareció "Sin conexión. Revisa tu internet e inténtalo de nuevo." con el botón Reintentar. No pasó a error de pantalla completa.

  ![Error al paginar](screenshots/e2_error_paginacion.jpeg)
- **(c) Bug y corrección:** ninguno.

## E3 — Búsqueda sin resultados

- **(a) Qué esperaba:** buscar un nombre que no existe (por ejemplo `xyz`) devuelve `{"count":0,...,"results":[]}` (observado en la API). El ViewModel emite `Empty("xyz")` y se ve *"Ningún registro del Holocrón coincide con «xyz»"*. Esto también lo verifica la prueba `busquedaSinResultados_emiteEmpty`.
- **(b) Qué pasó realmente:** busqué `pepe` y salió "Ningún registro del Holocrón coincide con «pepe»". No quedó la pantalla en blanco ni salió error.

  ![Búsqueda vacía](screenshots/e3_busqueda_vacia.jpeg)
- **(c) Bug y corrección:** ninguno.

## E4 — Recurso inexistente (`detalle/17`)

- **(a) Qué esperaba:** `people/17/` responde 404 (observado en la API). Retrofit lanza `HttpException(404)` y se muestra *"No encontramos ese registro en el Holocrón."* con "Reintentar". La app no se cierra.
- **Cómo lo probé:** agregué temporalmente un botón en `HomeScreen` que navegaba a `Rutas.detalle(17)`. Después lo quité del código.
- **(b) Qué pasó realmente:** salió "No encontramos ese registro en el Holocrón." con el botón Reintentar, y la app no se cerró. En Logcat quedó `Fallo de red: HttpException` con `HTTP 404`.

  ![404](screenshots/e4_404.jpeg)
- **(c) Bug y corrección:** ninguno. El log dice "Fallo de red" aunque en realidad es un 404; es solo el texto del log, el usuario ve el mensaje correcto.

## E5 — Rotación durante la carga

- **(a) Qué esperaba:** al rotar, el `LaunchedEffect(id)` se ejecuta otra vez, pero `DetalleViewModel.cargar(id)` ve que `id == idActual` y no hace nada. El spinner sigue y luego aparece el detalle. En Logcat (filtro `Holocron`) aparece **un solo** `Detalle 1 en ... ms`. Esto también lo verifica la prueba `detalle_noDuplicaPeticionAlLlamarDosVecesConMismoId`.
- **(b) Qué pasó realmente:** abrí el detalle de Luke y giré el teléfono mientras todavía cargaba. El detalle terminó de cargar en horizontal y en Logcat salió una sola línea de detalle (1005 ms). También lo probé en la lista de personajes: la lista se mantuvo y no volvió a salir el spinner.

  ![Rotación en el detalle](screenshots/e5_rotacion_detalle.jpeg)

  ![Rotación en la lista](screenshots/e5_rotacion.jpeg)

  ![Logcat E5](screenshots/e5_logcat.png)

  (La línea dice "PARALELO" porque en ese momento todavía tenía el código temporal del E6.)

  **Algo que encontré:** en un primer intento salieron dos líneas de detalle. Revisando, el problema no era la app sino el código temporal que usé para abrir el detalle directo: al rotar volvía a navegar a `detalle/1` y eso creaba otra pantalla con otro ViewModel. Lo arreglé para que navegara una sola vez y ahí salió una sola petición.
- **(c) Bug y corrección:** ninguno.

## E6 — Secuencial frente a paralelo

Función temporal que agregué en `StarWarsRepository` para medir. Para medir las dos versiones en las mismas condiciones las llamé alternadas (secuencial, paralelo, secuencial...) desde una corrutina temporal al abrir la app. Después borré todo ese código.

```kotlin
suspend fun obtenerDetalleSecuencial(id: Int): Result<DetallePersonaje> = safeCall {
    val inicio = System.currentTimeMillis()
    val dto = api.getPersonaje(id)
    val planeta = api.getPlaneta(dto.homeworld.idDesdeUrl()).name
    val peliculas = mutableListOf<String>()
    for (url in dto.films) {
        peliculas += api.getPelicula(url.idDesdeUrl()).title
    }
    Log.d(TAG, "Detalle SECUENCIAL $id en ${System.currentTimeMillis() - inicio} ms")
    dto.toDetalle(planeta, peliculas)
}
```

Mediciones con el detalle de **Luke Skywalker (id 1)**: 1 personaje + 1 planeta + 4 películas, en el teléfono con datos móviles 5G.

| Intento | Secuencial (ms) | Paralelo (ms) |
|---|---|---|
| 1 | 634 | 272 |
| 2 | 566 | 294 |
| 3 | 579 | 294 |
| **Promedio** | **593** | **287** |

**Comparación con la estimación del Tema 5** (~1800 ms secuencial, ~600 ms paralelo): los dos tiempos salieron más bajos de lo que estimé, pero la proporción se parece: en paralelo tardó más o menos la mitad. Secuencial son 6 peticiones una tras otra (unos 100 ms cada una); en paralelo son 2 "turnos": primero el personaje y luego las 5 restantes al mismo tiempo.

Razones por las que los números reales pueden no coincidir:
- La latencia de cada petición varía. Desde mi red, `curl` midió entre ~350 ms y ~1250 ms por petición a swapi.dev.
- La primera petición paga el costo del DNS y del handshake TLS. Las siguientes reutilizan la conexión de OkHttp.
- En paralelo, el tiempo total lo marca la petición **más lenta**, no el promedio.
- OkHttp limita las peticiones simultáneas por host (5 por defecto). Con 5 peticiones paralelas se llega justo a ese límite.

![Logcat E6](screenshots/e6_logcat.png)

---

## Bonus — Opción C: pruebas unitarias del ViewModel

- Se creó la interfaz [`StarWarsDataSource`](app/src/main/java/com/sebastianllano/holocron/data/repository/StarWarsDataSource.kt). `StarWarsRepository` la implementa, y los ViewModels y el `AppContainer` dependen de la interfaz, no de la clase concreta.
- [`FakeRepository`](app/src/test/java/com/sebastianllano/holocron/FakeRepository.kt) devuelve resultados controlados sin red: éxito, lista vacía o `IOException`.
- [`PersonajesViewModelTest`](app/src/test/java/com/sebastianllano/holocron/PersonajesViewModelTest.kt) usa `kotlinx-coroutines-test`. `Dispatchers.setMain(StandardTestDispatcher())` reemplaza el hilo principal, porque `viewModelScope` usa `Dispatchers.Main`, que no existe en la JVM. `advanceUntilIdle()` ejecuta las coroutines pendientes.

| Prueba | Verifica |
|---|---|
| `cargaInicial_emiteSuccess` | `init` carga la página 1 y emite `Success` |
| `busquedaSinResultados_emiteEmpty` | `buscar("  xyz  ")` recorta el texto y emite `Empty("xyz")` |
| `fallaDeRed_emiteErrorConMensajeDeConexion` | Una `IOException` se convierte en `Error` con el mensaje amable |
| `reintentar_trasError_cargaLaLista` | `reintentar()` repite la última operación |
| `errorAlPaginar_conservaLaLista` | El fallo en `cargarMas()` no borra la lista |
| `detalle_noDuplicaPeticionAlLlamarDosVecesConMismoId` | Simula la rotación: una sola petición |

Además, [`MappersTest`](app/src/test/java/com/sebastianllano/holocron/MappersTest.kt) cubre el Checkpoint 3.4 (`idDesdeUrl`, `aDoubleONull`, `"unknown"` → `null`).

Ejecución: `./gradlew testDebugUnitTest` dio **9 pruebas, 0 fallos**.
