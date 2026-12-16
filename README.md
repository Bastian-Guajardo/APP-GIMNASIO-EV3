# MiGYM — App de rutinas de gimnasio

Aplicacion Android nativa para armar y seguir una rutina de gimnasio.
Cada usuario inicia sesion con su cuenta y mantiene su propia lista de
ejercicios, con las series que lleva en cada uno.

Proyecto de la asignatura **Aplicaciones Moviles para IoT** (TI3V42) — INACAP.

## Pantallas

| Pantalla | Que hace |
|---|---|
| `LoginActivity` | Entrada a la app. Valida correo y clave antes de consultar a Firebase. |
| `RegisterActivity` | Crea la cuenta. Valida nombre, correo, largo de la clave, que ambas coincidan y los terminos. |
| `ListActivity` | Lista de ejercicios del usuario en un `RecyclerView`. Boton `+1 Serie` por fila. |
| `AddActivity` | Agrega ejercicios desde un `Spinner` de grupos musculares. |
| `DetailActivity` | Muestra los datos del ejercicio tocado y permite quitarlo. |
| `IaActivity` | Entrenador virtual. Hoy responde con un texto de ejemplo. |

## Tecnologias

- Kotlin con Views y XML (sin Compose)
- `RecyclerView` + adaptador propio (`EjercicioAdapter`)
- Material 3
- Firebase Authentication (correo y contrasena)
- minSdk 24 · targetSdk 36 · AGP 9.2.1

## Como ejecutarlo

1. Clonar el repositorio y abrirlo en Android Studio.
2. Esperar el **Gradle Sync**. El archivo `app/google-services.json` ya viene
   en el repositorio, no hay que agregarlo.
3. Ejecutar (**Run**) en un emulador o telefono con Android 7.0 o superior.
4. Crear una cuenta desde la pantalla de registro, o entrar con la cuenta de
   prueba entregada aparte.

> Las credenciales de la cuenta de prueba **no se publican aqui**: se entregan
> por el Ambiente de Aprendizaje (AAI).

## Como estan guardados los datos

Los ejercicios viven en memoria, en el objeto `MisEjercicios`, separados por
el UID que entrega Firebase. Dos cuentas distintas no comparten la lista,
pero al cerrar la app los cambios se pierden: todavia no hay base de datos.

Las cuentas si son reales y viven en Firebase, por lo que una cuenta creada
en un dispositivo sirve para entrar desde otro.

## Estructura

```
app/src/main/
├── java/com/example/migym/
│   ├── LoginActivity.kt       RegisterActivity.kt
│   ├── ListActivity.kt        AddActivity.kt
│   ├── DetailActivity.kt      IaActivity.kt
│   ├── Ejercicio.kt           modelo (data class)
│   ├── EjercicioAdapter.kt    adaptador del RecyclerView
│   └── MisEjercicios.kt       listas por usuario
└── res/
    ├── layout/                una pantalla por XML + item_ejercicio.xml
    └── values/                strings, colors, themes, arrays
```

## Integrantes

- [@RafaValdivia](https://github.com/RafaValdivia)
- [@Bastian-Guajardo](https://github.com/Bastian-Guajardo)
