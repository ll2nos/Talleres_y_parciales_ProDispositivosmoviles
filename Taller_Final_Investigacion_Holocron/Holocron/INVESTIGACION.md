# Investigación — Arquitectura de apps Android (Holocrón Galáctico)

Cada tema responde todas las preguntas en máximo 250 palabras y cita fuentes oficiales.

---

## Tema 1 — Arquitectura recomendada por Google

**1. Capas.** Google recomienda al menos dos capas:
- **Capa de UI:** muestra los datos y recibe las acciones del usuario. Está formada por los elementos de UI (Composables) y los *state holders* (ViewModels).
- **Capa de datos:** contiene la lógica de negocio y el acceso a los datos (repositorios y fuentes de datos como una API).

Existe también una **capa de dominio** opcional, con casos de uso, para lógica compleja o reutilizada. El Holocrón no la necesita.

**2. Fuente única de verdad.** Cada dato tiene un solo dueño, y solo ese dueño puede modificarlo. Los demás lo leen y le piden cambios. En la capa de datos, el Repository es la única puerta a la información de SWAPI. En la UI, el dueño del estado de cada pantalla es su ViewModel (`_uiState` es privado).

**3. Mis clases en las capas:**

```
UI     : HomeScreen, PersonajesScreen, DetalleScreen, PeliculasScreen, HolocronNavHost
         PersonajesViewModel, DetalleViewModel, PeliculasViewModel (+ sus UiState)
           │ suspend fun → Result<T>
DATOS  : StarWarsRepository (implementa StarWarsDataSource)
           ├── StarWarsApiService + RetrofitClient + DTOs
           └── StarWarsMappers → Personaje, DetallePersonaje, Pelicula
DI     : AppContainer (creado por HolocronApp)
```

**Fuentes:**
- https://developer.android.com/topic/architecture
- https://developer.android.com/topic/architecture/data-layer

---

## Tema 2 — MVVM y Flujo de Datos Unidireccional

**1. En Compose:**
- **Model:** los datos y cómo se obtienen. En el Holocrón son `StarWarsRepository` y los modelos (`Personaje`, `DetallePersonaje`, `Pelicula`).
- **View:** las funciones `@Composable`. Solo dibujan el estado que reciben y avisan de los eventos (clic en "Buscar", "Cargar más"). No guardan datos de negocio.
- **ViewModel:** guarda el `UiState` de la pantalla, sobrevive a cambios de configuración y convierte eventos en llamadas al Repository dentro de `viewModelScope`.

**2. `StateFlow` y no `MutableStateFlow`.** Exponer solo lectura garantiza el flujo unidireccional: el estado baja y los eventos suben como llamadas a funciones (`buscar()`, `reintentar()`). Si la View pudiera escribir el estado, cualquier Composable podría ponerlo en `Success` con una lista vacía o borrar un error. El estado dejaría de tener un dueño y los bugs serían difíciles de rastrear. Por eso en mi código `_uiState` es `private` y se expone `uiState = _uiState.asStateFlow()`.

**3. Rotación.** Al rotar, Android destruye la Activity y recrea los Composables, así que todo lo guardado en `remember` se pierde. El ViewModel, en cambio, está ligado al `ViewModelStore` del destino de navegación, que sobrevive al cambio de configuración. La nueva composición obtiene la **misma** instancia con `viewModel()` y vuelve a observar su `StateFlow` sin repetir la petición.

**Fuentes:**
- https://developer.android.com/topic/architecture/ui-layer
- https://developer.android.com/topic/libraries/architecture/viewmodel

---

## Tema 3 — Patrón Repository, DTO y Mapper

**1. Problema que resuelve.** El Repository aísla a la app de *dónde* y *cómo* se obtienen los datos. Los ViewModels solo conocen funciones como `obtenerDetalle(id): Result<DetallePersonaje>`. Si mañana la API cambiara a otra con distinto JSON, cambiarían los DTOs, el ApiService y los mappers. **Los ViewModels y las pantallas no se tocarían**, porque siguen recibiendo los mismos modelos de dominio.

**2. DTO frente a modelo de dominio.**
- El **DTO** refleja el JSON tal como llega. En `PersonajeDto`, `mass` es `String` porque SWAPI envía `"77"`, `"unknown"` o `"1,358"`.
- El **modelo de dominio** es limpio y tipado. En `DetallePersonaje`, `masaKg` es `Double?`: `"77"` → `77.0`, `"1,358"` → `1358.0` y `"unknown"` → `null`.

El DTO describe a la API. El modelo describe lo que la app necesita.

**3. Dónde limpiar.** En el **mapper de la capa de datos** (`aDoubleONull()` quita la coma y usa `toDoubleOrNull()`). Las razones:
- La limpieza se hace una sola vez y la reutilizan todas las pantallas.
- Se puede probar con JUnit sin emulador (`MappersTest`).
- El Composable solo debe dibujar. Si limpiara datos, se recalcularía en cada recomposición y mezclaría responsabilidades.

La UI solo decide la **presentación**: `null` → "Desconocido".

**Fuentes:**
- https://developer.android.com/topic/architecture/data-layer
- https://square.github.io/retrofit/

---

## Tema 4 — Modelado de estados de UI

**1. `sealed interface` frente a varios `Boolean`.** Con `isLoading`, `hasError` e `isEmpty` existen 2³ = 8 combinaciones, y la mayoría no tienen sentido. Una `sealed interface` declara exactamente los estados válidos. Además, `when (state)` obliga al compilador a verificar que la pantalla maneja **todos** los casos. Cada estado lleva solo sus datos: `Error` lleva el mensaje y `Success` lleva la lista.

**2. Estados de la lista de personajes:**
1. `Loading`: carga inicial o búsqueda en curso.
2. `Success` con `hayMas = true`: muestra el botón "Cargar más".
3. `Success` con `cargandoMas = true`: spinner pequeño al final y la lista visible.
4. `Success` con `errorPaginacion != null`: lista conservada, mensaje y botón para reintentar la página.
5. `Success` con `hayMas = false`: última página o resultado de búsqueda.
6. `Empty(consulta)`: la búsqueda no trajo resultados.
7. `Error(mensaje)`: fallo de pantalla completa, con "Reintentar".

**3. Estado imposible.** Es una combinación de valores que no puede ocurrir en la realidad pero que el tipo permite. Por ejemplo, `isLoading = true` y `hasError = true` a la vez, o `Error` con una lista llena. Con la `sealed interface`, el estado es **uno solo** a la vez y cada variante tiene sus propios campos, así que esas combinaciones no se pueden escribir.

**Fuentes:**
- https://developer.android.com/topic/architecture/ui-layer
- https://developer.android.com/topic/architecture/ui-layer/stateholders

---

## Tema 5 — Coroutines: concurrencia estructurada y peticiones en paralelo

**1. Concurrencia estructurada.** Toda coroutine vive dentro de un *scope* que define su ciclo de vida. Un padre espera a sus hijas, y si se cancela, cancela a todas. Así ninguna coroutine queda huérfana ni gasta red sin necesidad.
- `viewModelScope` cancela todo cuando se destruye el ViewModel, por ejemplo al pulsar "Volver".
- `coroutineScope { }` en `obtenerDetalle` agrupa las peticiones paralelas. Termina cuando terminan todas y, si una falla, cancela las demás.

**2. `launch` frente a `async`.**
- `launch` inicia un trabajo que no devuelve valor. Lo uso en el ViewModel para lanzar una carga y actualizar el estado.
- `async` devuelve un `Deferred<T>` cuyo resultado se obtiene con `await()`. Lo uso en el Repository para el planeta y cada película, porque necesito los resultados para combinarlos.

**3. Estimación para Luke** (1 personaje + 1 planeta + 4 películas, unos 300 ms cada petición):
- **Secuencial:** 6 × 300 = **~1800 ms**.
- **Paralelo:** primero el personaje (300 ms), porque sin él no se conocen las URLs. Luego las otras 5 peticiones al mismo tiempo, que tardan lo que la más lenta (~300 ms). Total **~600 ms**.

**4. Relanzar `CancellationException`.** Es el mecanismo con el que una coroutine se detiene. Si un `catch (e: Exception)` la atrapa y la convierte en `Result.failure`, la coroutine cancelada seguiría ejecutándose y la UI mostraría un "error" falso al salir de la pantalla. Por eso `safeCall` la relanza.

**Fuentes:**
- https://developer.android.com/kotlin/coroutines
- https://developer.android.com/kotlin/coroutines/coroutines-best-practices
- https://kotlinlang.org/docs/composing-suspending-functions.html

---

## Tema 6 — Manejo de errores en red

**1. `IOException` frente a `HttpException`.**
- `IOException` significa que la petición **no llegó** o no se completó: `UnknownHostException` (no hay DNS o internet) o `SocketTimeoutException` (el servidor no respondió a tiempo). Es lo que ocurre **sin internet**.
- `HttpException` (Retrofit) significa que el servidor **sí respondió**, pero con un código fuera del rango 2xx. Al pedir `people/17/`, SWAPI responde **404**, así que ocurre `HttpException` con `code() == 404`.

**2. Ventaja de `Result<T>`.** El tipo de retorno obliga al ViewModel a manejar ambos caminos (`fold(onSuccess, onFailure)`), así que no se puede "olvidar" un `try/catch`. Ninguna excepción de red escapa y tumba la app. El ViewModel queda simple y fácil de probar: el `FakeRepository` solo devuelve `Result.failure(IOException())`. La traducción a texto (`aMensajeUsuario()`) queda en la UI.

**3. Mensajes para el usuario:**

| Caso | Mensaje |
|---|---|
| Sin internet | "Sin conexión. Revisa tu internet e inténtalo de nuevo." |
| Recurso no encontrado (404) | "No encontramos ese registro en el Holocrón." |
| Error del servidor (5xx) | "Los servidores del Holocrón tienen problemas. Intenta más tarde." |

**Fuentes:**
- https://square.github.io/retrofit/
- https://developer.android.com/topic/architecture/data-layer
- https://developer.android.com/kotlin/coroutines/coroutines-best-practices
