# Mini Proyecto: Higher Order Functions en Criptografía

**Curso:** Programación Funcional y Reactiva
**Lenguaje:** Scala 3 (3.3.4)
**Autor:** Patricio Rivas

Motor de cifrado en Scala 3. Los cifrados César y XOR están escritos como **lambdas guardadas en `val`**, y se pasan como parámetro a la función de orden superior `procesarMensaje`, que los aplica con `map` y controla los errores con `Try / Success / Failure`.

---

## Tabla de contenidos

1. [Estructura del repositorio](#estructura-del-repositorio)
2. [Cómo ejecutar](#cómo-ejecutar)
3. [Desarrollo](#desarrollo)
4. [Pruebas y resultados](#pruebas-y-resultados)
5. [Preguntas para reflexionar](#preguntas-para-reflexionar)
6. [Conclusiones](#conclusiones)

---

## Estructura del repositorio

```
miniproyectoPatricio/
├── README.md                       # Documentación (esta wiki)
├── build.sbt                       # Configuración de sbt (Scala 3.3.4)
├── project/build.properties        # Versión de sbt
├── src/main/scala/MotorCifrado.scala  # Código fuente
├── salida_ejecucion.txt            # Salida completa de la ejecución
└── capturas/                       # Capturas de pantalla
```

---

## Cómo ejecutar

```bash
sbt run
```

O sin sbt: `scala run src/main/scala/MotorCifrado.scala`. En Windows, ejecutar antes `chcp 65001` para que se vean los acentos.

---

## Desarrollo

### 1. Cifrado César (lambda)

E(x, k) = (pos(x) + k) mod 26

```scala
val cifrarCesar: (Char, Int) => Char = (c, k) =>
  if k.abs > 25 then throw IllegalArgumentException(s"Clave inválida: $k (debe estar entre -25 y 25)")
  else if c == ' ' then c
  else if c >= 'A' && c <= 'Z' then ('A' + Math.floorMod(c - 'A' + k, 26)).toChar
  else if c >= 'a' && c <= 'z' then ('a' + Math.floorMod(c - 'a' + k, 26)).toChar
  else throw IllegalArgumentException(s"Carácter no soportado: '$c'")

val descifrarCesar: (Char, Int) => Char = (c, k) => cifrarCesar(c, -k)
```

- `c - 'A'` convierte la letra en su posición (A = 0, B = 1, ...).
- `Math.floorMod` aplica el `mod 26` y evita resultados negativos cuando la clave es negativa (descifrado).
- `descifrarCesar` reutiliza la misma lambda con la clave invertida.

### 2. Cifrado XOR (lambda con `^`)

E(x, k) = ASCII(x) ⊕ k

```scala
val cifrarXor: (Char, Int) => Char = (c, k) =>
  if k < 0 || k > 127 then throw IllegalArgumentException(s"Clave inválida: $k (debe estar entre 0 y 127)")
  else if c > 127 then throw IllegalArgumentException(s"Carácter no soportado: '$c'")
  else (c ^ k).toChar
```

La misma lambda sirve para cifrar y descifrar: `(x ^ k) ^ k = x`.

### 3. Función de orden superior `procesarMensaje`

```scala
def procesarMensaje(msg: String, k: Int, f: (Char, Int) => Char): Try[String] =
  Try {
    if msg == null || msg.isBlank then throw IllegalArgumentException("Mensaje vacío o nulo")
    msg.map(c => f(c, k))
  }
```

| Parámetro | Tipo | Descripción |
|-----------|------|-------------|
| `msg` | `String` | Mensaje |
| `k` | `Int` | Clave |
| `f` | `(Char, Int) => Char` | Función de cifrado (lambda) |
| retorno | `Try[String]` | `Success` con el resultado o `Failure` con el error |

Aplica `f` a cada carácter con `map`. Cualquier excepción lanzada por la lambda queda atrapada por `Try`.

### 4. Mostrar el resultado con Success / Failure

```scala
val mostrar: (String, Try[String]) => Unit = (titulo, r) =>
  r match
    case Success(texto) => println(s"$titulo -> $texto")
    case Failure(e)     => println(s"$titulo -> Error: ${e.getMessage}")
```

---

## Pruebas y resultados

Salida real de `sbt run`. La salida completa está en [`salida_ejecucion.txt`](salida_ejecucion.txt).

![Ejecución completa](capturas/00_ejecucion_completa.png)

### Ejemplo César: "AD" con k = 1

```scala
mostrar("AD", procesarMensaje("AD", 1, cifrarCesar))
```

```text
=== Ejemplo César: "AD" con k = 1 ===
AD -> BE
```

A (0): (0 + 1) mod 26 = 1 → B · D (3): (3 + 1) mod 26 = 4 → E

![Ejemplo César AD](capturas/01_ejemplo_cesar.png)

### Caso César: "FUNCIONAL" con k = 3

```scala
val cesar = procesarMensaje("FUNCIONAL", 3, cifrarCesar)
mostrar("Cifrado", cesar)
mostrar("Descifrado (k = -3)", cesar.flatMap(t => procesarMensaje(t, -3, cifrarCesar)))
mostrar("Descifrado (lógica inversa)", cesar.flatMap(t => procesarMensaje(t, 3, descifrarCesar)))
```

```text
=== Caso César: "FUNCIONAL" con k = 3 ===
Cifrado -> IXQFLRQDO
Descifrado (k = -3) -> FUNCIONAL
Descifrado (lógica inversa) -> FUNCIONAL
```

![Caso César FUNCIONAL](capturas/02_caso_cesar.png)

### Caso XOR: "scala" con k = 5

```scala
"scala".foreach(c => println(s"'$c' = ${c.toInt} ^ 5 = ${c ^ 5} -> '${(c ^ 5).toChar}'"))
val xor = procesarMensaje("scala", 5, cifrarXor)
mostrar("Cifrado", xor)
mostrar("Descifrado (mismo k = 5)", xor.flatMap(t => procesarMensaje(t, 5, cifrarXor)))
```

```text
=== Caso XOR: "scala" con k = 5 ===
's' = 115 ^ 5 = 118 -> 'v'
'c' = 99 ^ 5 = 102 -> 'f'
'a' = 97 ^ 5 = 100 -> 'd'
'l' = 108 ^ 5 = 105 -> 'i'
'a' = 97 ^ 5 = 100 -> 'd'
Cifrado -> vfdid
Descifrado (mismo k = 5) -> scala
```

![Caso XOR scala](capturas/03_caso_xor.png)

### Manejo de errores

```scala
mostrar("Mensaje vacío", procesarMensaje("", 3, cifrarCesar))
mostrar("Mensaje nulo", procesarMensaje(null, 3, cifrarCesar))
mostrar("César con k = 1000", procesarMensaje("FUNCIONAL", 1000, cifrarCesar))
mostrar("XOR con k = 99999", procesarMensaje("scala", 99999, cifrarXor))
mostrar("César con \"HOLA!\"", procesarMensaje("HOLA!", 3, cifrarCesar))
mostrar("XOR con \"año\"", procesarMensaje("año", 5, cifrarXor))
```

```text
=== Manejo de errores ===
Mensaje vacío -> Error: Mensaje vacío o nulo
Mensaje nulo -> Error: Mensaje vacío o nulo
César con k = 1000 -> Error: Clave inválida: 1000 (debe estar entre -25 y 25)
XOR con k = 99999 -> Error: Clave inválida: 99999 (debe estar entre 0 y 127)
César con "HOLA!" -> Error: Carácter no soportado: '!'
XOR con "año" -> Error: Carácter no soportado: 'ñ'
```

Todos los errores se capturan como `Failure` y el programa no se detiene.

![Manejo de errores](capturas/04_manejo_errores.png)

---

## Preguntas para reflexionar

### ¿Por qué XOR es su propia inversa con `^` y César necesita invertir el signo de la clave?

XOR invierte los bits donde la clave tiene un 1; invertirlos otra vez los deja como estaban: `(x ^ k) ^ k = x`. César, en cambio, es una suma: sumar `k` dos veces desplaza `2k`. Para deshacer una suma hay que restar, por eso `descifrarCesar` usa `-k`.

### ¿Qué ventajas ofrece `map` sobre un `for` tradicional?

`map` crea un `String` nuevo sin modificar el original ni usar variables mutables. No hay índices que manejar, y en una línea (`msg.map(c => f(c, k))`) dice exactamente qué se hace: aplicar `f` a cada carácter.

### ¿Cómo ayuda el tipado estático al pasar funciones como argumentos?

El parámetro `f` es de tipo `(Char, Int) => Char`. Si se pasa una función con otra firma, por ejemplo `(c, k) => c ^ k`, que devuelve `Int`, el compilador da error antes de ejecutar el programa.

---

## Conclusiones

- Con lambdas en `val`, cambiar de cifrado es solo pasar otra función a `procesarMensaje`; el motor no cambia.
- `map` transforma el mensaje de forma inmutable.
- `Try` convierte los errores en valores (`Failure`), así el programa nunca se cae.
- Resultados verificados: `FUNCIONAL` → `IXQFLRQDO` → `FUNCIONAL` (César, k = 3) y `scala` → `vfdid` → `scala` (XOR, k = 5).
