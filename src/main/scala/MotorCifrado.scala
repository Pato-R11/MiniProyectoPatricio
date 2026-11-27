// Mini Proyecto: Higher Order Functions en Criptografía (Scala 3)
import scala.util.{Try, Success, Failure}

// Cifrado César como lambda: E(x, k) = (pos(x) + k) mod 26
val cifrarCesar: (Char, Int) => Char = (c, k) =>
  if k.abs > 25 then throw IllegalArgumentException(s"Clave inválida: $k (debe estar entre -25 y 25)")
  else if c == ' ' then c
  else if c >= 'A' && c <= 'Z' then ('A' + Math.floorMod(c - 'A' + k, 26)).toChar
  else if c >= 'a' && c <= 'z' then ('a' + Math.floorMod(c - 'a' + k, 26)).toChar
  else throw IllegalArgumentException(s"Carácter no soportado: '$c'")

// Descifrar César: misma lambda con la clave invertida
val descifrarCesar: (Char, Int) => Char = (c, k) => cifrarCesar(c, -k)

// Cifrado XOR como lambda: E(x, k) = ASCII(x) ^ k
val cifrarXor: (Char, Int) => Char = (c, k) =>
  if k < 0 || k > 127 then throw IllegalArgumentException(s"Clave inválida: $k (debe estar entre 0 y 127)")
  else if c > 127 then throw IllegalArgumentException(s"Carácter no soportado: '$c'")
  else (c ^ k).toChar

// Función de orden superior: recibe la función de cifrado como parámetro
def procesarMensaje(msg: String, k: Int, f: (Char, Int) => Char): Try[String] =
  Try {
    if msg == null || msg.isBlank then throw IllegalArgumentException("Mensaje vacío o nulo")
    msg.map(c => f(c, k))
  }

// Muestra el resultado con Success / Failure
val mostrar: (String, Try[String]) => Unit = (titulo, r) =>
  r match
    case Success(texto) => println(s"$titulo -> $texto")
    case Failure(e)     => println(s"$titulo -> Error: ${e.getMessage}")

@main def ejecutar(): Unit =
  println("=== Ejemplo César: \"AD\" con k = 1 ===")
  mostrar("AD", procesarMensaje("AD", 1, cifrarCesar))

  println("\n=== Caso César: \"FUNCIONAL\" con k = 3 ===")
  val cesar = procesarMensaje("FUNCIONAL", 3, cifrarCesar)
  mostrar("Cifrado", cesar)
  mostrar("Descifrado (k = -3)", cesar.flatMap(t => procesarMensaje(t, -3, cifrarCesar)))
  mostrar("Descifrado (lógica inversa)", cesar.flatMap(t => procesarMensaje(t, 3, descifrarCesar)))

  println("\n=== Caso XOR: \"scala\" con k = 5 ===")
  "scala".foreach(c => println(s"'$c' = ${c.toInt} ^ 5 = ${c ^ 5} -> '${(c ^ 5).toChar}'"))
  val xor = procesarMensaje("scala", 5, cifrarXor)
  mostrar("Cifrado", xor)
  mostrar("Descifrado (mismo k = 5)", xor.flatMap(t => procesarMensaje(t, 5, cifrarXor)))

  println("\n=== Manejo de errores ===")
  mostrar("Mensaje vacío", procesarMensaje("", 3, cifrarCesar))
  mostrar("Mensaje nulo", procesarMensaje(null, 3, cifrarCesar))
  mostrar("César con k = 1000", procesarMensaje("FUNCIONAL", 1000, cifrarCesar))
  mostrar("XOR con k = 99999", procesarMensaje("scala", 99999, cifrarXor))
  mostrar("César con \"HOLA!\"", procesarMensaje("HOLA!", 3, cifrarCesar))
  mostrar("XOR con \"año\"", procesarMensaje("año", 5, cifrarXor))
