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