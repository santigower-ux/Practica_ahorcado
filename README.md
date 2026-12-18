# Practica_ahorcado

Juego del ahorcado en consola, desarrollado en Java con Spring Boot para la práctica de medición PSM de CMEPPS (curso 2026/2027).

Al arrancar, un menú permite elegir entre jugar contra el sistema (v1.0) o una competición de dos jugadores (v1.1).

## Versión 1.1 (incremento 2)

Competición de dos jugadores al mejor de cinco:

| Historia | Funcionalidad |
|---|---|
| HU-05 (#6) | Un jugador propone la palabra sin mostrarla al rival. El primer proponente se sortea y los roles se alternan en cada partida. |
| HU-06 (#7) | Se acumulan las victorias y gana el primero que llega a tres. |
| HU-07 (#8) | Repetir una letra ya introducida no consume intento. |
| HU-08 (#9) | Las funcionalidades de v1.0 se mantienen y sus pruebas siguen superándose. |

La palabra propuesta debe tener solo letras y estar en el diccionario, en singular o infinitivo. En una terminal no se ve al teclearla. En la consola de un IDE sí se ve, y al pulsar Intro se tapa con líneas en blanco.

## Versión 1.0 (incremento 1)

Partida de un jugador contra el sistema:

| Historia | Funcionalidad |
|---|---|
| HU-01 (#1) | El sistema elige una palabra del conjunto predefinido y la muestra con un guion por letra. |
| HU-02 (#2) | El jugador introduce letras; cada letra acertada aparece en todas sus posiciones. |
| HU-03 (#3) | Cada fallo se registra y avanza el dibujo del ahorcado, hasta un máximo de seis. |
| HU-04 (#4) | La partida termina con victoria al descubrir la palabra o con derrota al sexto fallo. |

Las entradas que no son una sola letra se rechazan sin contar como fallo.

## Requisitos

- JDK 21 o superior
- Maven 3.9 o superior

## Compilar y probar

```
mvn package
```

Compila el código, ejecuta las pruebas JUnit y genera `target/ahorcado-1.1.0.jar`.

## Ejecutar

```
java -jar target/ahorcado-1.1.0.jar
```

Conviene ejecutarlo desde una terminal para que la palabra propuesta no se vea al escribirla.

## Configuración

Los parámetros están en `src/main/resources/application.properties`:

| Propiedad | Uso |
|---|---|
| `ahorcado.max-fallos` | Número máximo de fallos por partida (6) |
| `ahorcado.palabras` | Palabras entre las que elige el sistema en el modo de un jugador |
| `ahorcado.validar-diccionario` | `true`: la palabra propuesta debe estar en el diccionario. `false`: se admite cualquier palabra formada solo por letras |

También se pueden cambiar al ejecutar, por ejemplo:

```
java -jar target/ahorcado-1.1.0.jar --ahorcado.validar-diccionario=false
```

## Estructura

```
src/main/java/es/uhu/ahorcado/
  AhorcadoApplication.java   arranque de Spring Boot
  JuegoAhorcado.java         menú y bucle del juego en consola (CommandLineRunner)
  config/                    propiedades del juego y beans
  consola/                   entrada y salida por consola
  modelo/                    Partida, Competicion y sus estados
  servicio/                  selección y validación de palabras
  vista/                     dibujo del ahorcado
src/main/resources/
  application.properties     configuración
  palabras.txt               diccionario
```

## Diccionario

`src/main/resources/palabras.txt` es la lista de palabras con la que se comprueba que la palabra propuesta existe. Procede del fichero `words.spanish.latin1` del paquete `wspanish` de Debian, versión 1.0.30 (<https://sources.debian.org/src/wspanish/1.0.30/>), cuya lista de palabras es de dominio público. Se ha convertido de Latin-1 a UTF-8 sin otros cambios: 86.016 palabras en minúsculas y en forma de diccionario, sin plurales ni formas verbales.

## Documentación de la práctica

- `Plan_PSM_E1.pdf`: plan de medición (E1).