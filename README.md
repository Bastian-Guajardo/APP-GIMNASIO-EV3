# MiGYM — App de rutinas de gimnasio

Aplicacion Android nativa para armar y seguir una rutina de gimnasio.
Cada usuario inicia sesion con su cuenta y mantiene su propia lista de
ejercicios, con las series que lleva en cada uno. Los ejercicios se guardan en
la nube y un entrenador con IA responde usando solo los de esa lista.

Proyecto de la asignatura **Aplicaciones Moviles para IoT** (TI3V42) — INACAP.

## Pantallas

| Pantalla | Que hace |
|---|---|
| `LoginActivity` | Entrada a la app. Valida correo y clave antes de consultar a Firebase. |
| `RegisterActivity` | Crea la cuenta. Valida nombre, correo, largo de la clave, que ambas coincidan y los terminos. |
| `ListActivity` | Lee los ejercicios del usuario desde Firestore, ordenados por nombre, en un `RecyclerView`. El boton `+1 Serie` de cada fila guarda el cambio. |
| `AddActivity` | Catalogo por grupo muscular con un `Spinner`. El `+` abre el formulario con los datos ya puestos y `Nuevo ejercicio` lo abre vacio. |
| `NuevoEjercicioActivity` | Formulario que valida nombre, grupo y descanso, y guarda el ejercicio en Firestore. Las series parten en 0. |
| `DetailActivity` | Muestra los datos del ejercicio tocado y permite eliminarlo. |
| `IaActivity` | Entrenador virtual. Lee los ejercicios guardados y le pide la respuesta a Gemini. |

## Tecnologias

- Kotlin con Views y XML (sin Compose)
- `RecyclerView` + adaptador propio (`EjercicioAdapter`)
- Material 3
- Firebase Authentication (correo y contrasena)
- Cloud Firestore
- Firebase AI Logic con Gemini Developer API (modelo `gemini-3.5-flash-lite`)
- Firebase BoM 34.12.0
- minSdk 24 · targetSdk 36 · AGP 9.2.1

## Como ejecutarlo

1. Clonar el repositorio y abrirlo en Android Studio.
2. Esperar el **Gradle Sync**. El archivo `app/google-services.json` ya viene
   en el repositorio, no hay que agregarlo.
3. Ejecutar (**Run**) en un emulador o telefono con Android 7.0 o superior.
4. Crear una cuenta desde la pantalla de registro, o entrar con la cuenta de
   prueba entregada aparte. Una cuenta nueva parte con la lista vacia.

La app necesita conexion a internet para iniciar sesion y para usar la IA.

> Las credenciales de la cuenta de prueba **no se publican aqui**: se entregan
> por el Ambiente de Aprendizaje (AAI).

## Como estan guardados los datos

Cada ejercicio es un documento de Cloud Firestore, en la ruta:

```
usuarios / UID / ejercicios / ID automatico
```

| Campo | Tipo | Ejemplo |
|---|---|---|
| `nombre` | texto | Press inclinado |
| `grupo` | texto | Pecho |
| `series` | numero | 0 |
| `descanso` | texto | 60 seg |

El UID lo entrega Firebase Authentication al iniciar sesion. Las reglas de
Firestore solo dejan a cada cuenta leer y escribir en su propia ruta, por lo que
una cuenta no ve los ejercicios de otra. El resto de la base esta cerrado.

Los datos se conservan al cerrar la app, y la misma cuenta los ve desde otro
dispositivo.

## Como funciona la IA

1. La persona escribe su consulta. Si el campo esta vacio, no se envia nada.
2. La app lee en ese momento los ejercicios de la cuenta. Si no hay ninguno,
   pide agregar algunos y no consulta a Gemini.
3. Se envia a Gemini la consulta junto con la lista, y la respuesta se muestra
   en pantalla. Si falla la conexion, aparece un mensaje de error.

El modelo y la instruccion estan en `strings.xml`. No se envian el correo, el
UID ni otros datos de la cuenta.

## Estructura

```
app/src/main/
├── java/com/example/migym/
│   ├── LoginActivity.kt       RegisterActivity.kt
│   ├── ListActivity.kt        AddActivity.kt
│   ├── NuevoEjercicioActivity.kt
│   ├── DetailActivity.kt      IaActivity.kt
│   ├── Ejercicio.kt           modelo (data class)
│   └── EjercicioAdapter.kt    adaptador del RecyclerView
└── res/
    ├── layout/                una pantalla por XML + item_ejercicio.xml
    └── values/                strings, colors, themes, arrays
```

## Integrantes

- [@RafaValdivia](https://github.com/RafaValdivia)
- [@Bastian-Guajardo](https://github.com/Bastian-Guajardo)
