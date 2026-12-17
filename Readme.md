# Gestión concurrente de países y capitales

Aplicación Java que coordina lectores y escritores sobre un fichero de texto mediante semáforos. Se permiten hasta cuatro lectores simultáneos; un escritor obtiene acceso exclusivo. Si un lector no encuentra el país, espera hasta que un escritor añada información y vuelve a buscarlo.

## Clases

- `CoordinadorAcceso`: controla el acceso concurrente y despierta a los lectores tras una modificación.
- `RepositorioPaisCapital`: busca secuencialmente y añade registros con formato `país:capital`.
- `ServicioCapitales`: implementa las operaciones de consulta y escritura.
- `Lector` y `Escritor`: representan los hilos de la aplicación.
- `Main`: prepara y ejecuta la prueba con cuatro lectores y tres escritores.

## Compilar y ejecutar

Desde la carpeta del proyecto, en PowerShell:

```powershell
New-Item -ItemType Directory -Force out
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp out es.iesjuanbosco.paises.Main
```

La ejecución normal copia `paises.txt` a `paises-prueba.txt` antes de iniciar los hilos, de modo que cada prueba parte de los seis registros originales. Los lectores y escritores se lanzan sin sincronizar artificialmente su orden; por ello, el lector de España puede esperar a la actualización o encontrar el país ya añadido cuando realice su primera búsqueda. Para usar otro fichero existente, pásalo como argumento:

```powershell
java -cp out es.iesjuanbosco.paises.Main "C:\ruta\paises.txt"
```

## Feedback con la rúbrica
El trabajo presenta una implementación muy completa del problema de lectores y escritores, aunque existen algunos aspectos menores que podrían mejorarse.

En primer lugar, sería conveniente simplificar la declaración de determinadas constantes, ya que algunas representan valores muy evidentes y pueden hacer que el código resulte más extenso de lo necesario. También sería recomendable garantizar que el fichero inicial contenga siempre los datos previstos para la prueba, evitando que ejecuciones anteriores puedan alterar el escenario que se pretende comprobar.

Como aspectos positivos, la aplicación presenta una implementación concurrente muy sólida mediante hilos y semáforos. Garantiza la exclusión mutua entre lectores y escritores, limita correctamente a cuatro los lectores simultáneos y evita insertar países duplicados.

Destaca especialmente el mecanismo de control de versiones, que permite detectar actualizaciones producidas durante una consulta y evita que los lectores pierdan notificaciones. También es muy positiva la utilización de semáforos individuales para despertar a todos los lectores bloqueados después de una actualización, así como el mecanismo de turnos que reduce el riesgo de inanición de escritores.

Otro de los puntos fuertes es la excelente separación de responsabilidades entre las clases. La sincronización, el acceso físico al fichero, la lógica de aplicación y el comportamiento de los hilos están claramente diferenciados, lo que facilita la comprensión, el mantenimiento y la ampliación del programa.

También se valora muy positivamente el uso de constantes descriptivas, las convenciones de nomenclatura de Java, los bloques try/finally, la gestión de recursos y la comprobación de errores en el formato de los datos.

En conjunto, es un trabajo excelente que demuestra una comprensión avanzada de la programación concurrente en Java y una aplicación muy adecuada de los principios de diseño orientado a objetos.

`Calificación: 10/10.`