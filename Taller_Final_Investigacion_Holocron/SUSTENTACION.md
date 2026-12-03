# Preguntas de sustentación

## 1. ¿Qué pasa cuando toco «Cargar más»?

El botón está en `PersonajesScreen.kt` (línea 176) y llama a `cargarMas()` del `PersonajesViewModel` (línea 46). El ViewModel primero revisa que haya más páginas y que no esté cargando ya. Después pone `cargandoMas = true` para que salga el spinner pequeño y le pide la siguiente página al `StarWarsRepository`.

El Repository llama a `getPersonajes(page)` de `StarWarsApiService`. Ahí Retrofit hace el GET a `people/?page=N` y Gson convierte la respuesta en `PageDto`. Luego el mapper (`toPaginaPersonajes`) lo pasa a mi modelo `Personaje` y el Repository devuelve un `Result`.

De vuelta en el ViewModel, los personajes nuevos se agregan a la lista que ya había y el StateFlow cambia. La pantalla lo está observando con `collectAsStateWithLifecycle`, así que se recompone sola.

En resumen: **Screen → ViewModel → Repository → ApiService (Retrofit) → Mapper → Repository → ViewModel → Screen.**

## 2. ¿Dónde se convierte `"unknown"` en «Desconocido»?

Se hace en dos partes:
- En el mapper (`StarWarsMappers.kt`, línea 16), `aDoubleONull()` convierte `"unknown"` en `null`.
- En la UI (`Formatos.kt`, línea 15), `comoMasa()` muestra «Desconocido» cuando el valor es `null`.

Lo separé porque el mapper solo debería decir si hay dato o no; cómo se muestra lo decide la pantalla. Si en el mapper hubiera dejado el texto «Desconocido», la masa sería un `String` y ya no podría formatearla como número (por ejemplo `1.358 kg`). Y si todo estuviera en la UI, la pantalla tendría que saber que la API manda `"unknown"`, y eso no le corresponde.

## 3. ¿Qué cambio para usar el espejo de SWAPI?

Una sola línea: `BASE_URL` en `RetrofitClient.kt` (línea 10). Las dos APIs devuelven el mismo JSON, así que no hay que tocar nada más. Por eso dejé la URL en un solo lugar.

## 4. ¿Qué pasa con las peticiones en paralelo si pulso «Volver» mientras cargan?

Al volver, el `DetalleViewModel` se destruye y su `viewModelScope` se cancela. Como las peticiones están dentro de un `coroutineScope` en el Repository (línea 46), la cancelación también llega a los `async` del planeta y de las películas, y se cancelan todas.

Un detalle importante: en `safeCall` (línea 24) la `CancellationException` se vuelve a lanzar en vez de tratarla como error. Si no, saldría un error falso cada vez que el usuario se devuelve rápido.

## 5. ¿Y si falla una de las películas?

Sale la pantalla de error con «Reintentar», no un detalle a medias. Con `coroutineScope`, si una de las peticiones falla, cancela las demás y el error sube. `safeCall` lo convierte en `Result.failure` y el ViewModel pasa al estado `Error`.

Me pareció bien así, porque mostrar el personaje con películas faltantes podría confundir. Si quisiera mostrar lo que sí cargó, tendría que usar `supervisorScope` y manejar cada película por separado.

## 6. ¿Por qué no se vuelve a pedir el detalle al rotar?

Al rotar, la pantalla se recrea y el `LaunchedEffect` vuelve a llamar a `cargar(id)`. Pero el ViewModel no se destruye al rotar, así que sigue siendo el mismo y recuerda el id que ya cargó. En `DetalleViewModel.kt` (línea 27) puse `if (id == idActual) return`: si es el mismo id, no hace nada.

Lo comprobé en Logcat: después de rotar, sigue apareciendo una sola línea de «Detalle ...». También tengo una prueba unitaria que revisa que el repositorio se llame una sola vez.

## 7. ¿Qué tema de la investigación cambió cómo escribí el código?

El de los estados de la UI (Tema 4). Al principio pensaba usar solo Loading, Success y Error. Mientras investigaba me di cuenta de un caso: si ya tengo 20 personajes en pantalla y falla la página 3, con esos tres estados toda la pantalla pasaría a Error y el usuario perdería lo que ya estaba viendo.

Por eso le agregué a `Success` un campo `errorPaginacion` (en `PersonajesUiState.kt`). Cuando falla «Cargar más», en el ViewModel (línea 73) solo se llena ese campo y la lista sigue visible, con un botón de «Reintentar» al final. También agregué el estado `Empty` para cuando una búsqueda no encuentra nada, para que no se quede la pantalla en blanco.
