# Practica_ahorcado

Juego del ahorcado en consola, desarrollado en Java con Spring Boot para la práctica de medición PSM de CMEPPS (curso 2026/2027).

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

Compila el código, ejecuta las pruebas JUnit y genera `target/ahorcado-1.0.0.jar`.

## Ejecutar

```
java -jar target/ahorcado-1.0.0.jar
```

Otra opción, sin generar antes el jar:

```
mvn spring-boot:run
```

## Configuración

Las palabras y el número máximo de fallos están en `src/main/resources/application.properties`:

```
ahorcado.max-fallos=6
ahorcado.palabras=PROGRAMA,MEDICION,PROCESO,...
```

También se pueden cambiar al ejecutar, por ejemplo:

```
java -jar target/ahorcado-1.0.0.jar --ahorcado.palabras=CASA,PERRO
```

## Estructura

```
src/main/java/es/uhu/ahorcado/
  AhorcadoApplication.java   arranque de Spring Boot
  JuegoAhorcado.java         bucle de la partida en consola (CommandLineRunner)
  config/                    propiedades del juego y beans
  consola/                   entrada y salida por consola
  modelo/                    Partida y sus estados
  servicio/                  selección de la palabra
  vista/                     dibujo del ahorcado
```

## Diccionario

`src/main/resources/palabras.txt` es la lista de palabras con la que se comprueba que la palabra propuesta existe. Procede del fichero `words.spanish.latin1` del paquete `wspanish` de Debian, versión 1.0.30 (<https://sources.debian.org/src/wspanish/1.0.30/>), cuya lista de palabras es de dominio público. Se ha convertido de Latin-1 a UTF-8 sin otros cambios: 86.016 palabras en minúsculas y en forma de diccionario, sin plurales ni formas verbales.

## Documentación de la práctica

- `Plan_PSM_E1.pdf`: plan de medición (E1).
