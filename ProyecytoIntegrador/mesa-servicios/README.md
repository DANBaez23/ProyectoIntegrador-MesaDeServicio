# Mesa de servicios (ACT10 - Proyecto integrador, POO II, ESEIT)

Solución orientada a objetos para una mesa de servicios: solicitudes, prioridades,
asignación a técnicos y escalamiento. Trabajo individual.

## Requisitos
- Java 21 (JDK)
- Maven 3.9+ (opcional; también se puede compilar con `javac`)
- JUnit 5 (lo descarga Maven; sin Maven, usar `junit-platform-console-standalone.jar`)

## Estructura
```
src/main/java/mesa/
  dominio/          Solicitud, Cliente, Tecnico (abstracta), TecnicoNivel1, TecnicoNivel2,
                    Prioridad y EstadoSolicitud (clases con constantes) y 3 excepciones de dominio
  aplicacion/       MesaDeServicios, interfaces RepositorioSolicitudes y EstrategiaAsignacion,
                    AsignacionPrimerDisponible, AsignacionMenorCarga, PersistenciaException
  infraestructura/  RepositorioMemoria, RepositorioArchivo
  presentacion/     ConsolaMesa (demostración)
src/test/java/mesa/ ...  17 pruebas JUnit 5
```
Dirección de dependencias: presentacion -> infraestructura -> aplicacion -> dominio (sin ciclos).

## Construir y probar (Maven)
```
mvn clean test
```

## Ejecutar el programa (Maven)
```
mvn -q compile
java -cp target/classes mesa.presentacion.ConsolaMesa
```
Si la consola de Windows muestra "?" en lugar de tildes, agregar
`-Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8` al comando java.

## Alternativa sin Maven
```
javac -encoding UTF-8 -d out/main $(find src/main -name "*.java")
javac -encoding UTF-8 -cp out/main:junit-platform-console-standalone.jar -d out/test $(find src/test -name "*.java")
java -jar junit-platform-console-standalone.jar --class-path out/main:out/test --scan-class-path
java -cp out/main mesa.presentacion.ConsolaMesa
```

## Datos de demostración
Los crea `ConsolaMesa`: tres técnicos (Ana y Luis nivel 1, Marta nivel 2) y tres escenarios:
flujo exitoso, fallos de negocio controlados y fallo técnico traducido.
El escenario 3 usa la ruta `no-existe/respaldo.txt` para provocar una IOException a propósito.
