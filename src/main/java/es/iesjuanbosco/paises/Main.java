package es.iesjuanbosco.paises;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public final class Main {
    private static final int INDICE_ARGUMENTO_FICHERO = 0;
    private static final int SIN_ARGUMENTOS = 0;
    private static final String NOMBRE_FICHERO_INICIAL = "paises.txt";
    private static final String NOMBRE_COPIA_DE_PRUEBA = "paises-prueba.txt";
    private static final String ERROR_FICHERO_NO_DISPONIBLE =
            "El fichero indicado no existe o no se puede leer: %s";
    private static final String MENSAJE_FIN_PRUEBA =
            "Prueba finalizada. Fichero utilizado: %s";
    private static final String[] REGISTROS_INICIALES = {
        "Austria:Viena",
        "Francia:Paris",
        "Japon:Tokio",
        "Alemania:Berlin",
        "Portugal:Lisboa",
        "Italia:Roma"
    };

    private static final String LECTOR_AUSTRIA = "Lector-Austria";
    private static final String LECTOR_FRANCIA = "Lector-Francia";
    private static final String LECTOR_JAPON = "Lector-Japon";
    private static final String LECTOR_ESPANA = "Lector-Espana";
    private static final String PAIS_AUSTRIA = "Austria";
    private static final String PAIS_FRANCIA = "Francia";
    private static final String PAIS_JAPON = "Japon";
    private static final String PAIS_ESPANA = "España";
    private static final String ESCRITOR_ESPANA = "Escritor-Espana";
    private static final String ESCRITOR_BELGICA = "Escritor-Belgica";
    private static final String ESCRITOR_ITALIA = "Escritor-Italia";
    private static final String CAPITAL_MADRID = "Madrid";
    private static final String PAIS_BELGICA = "Belgica";
    private static final String CAPITAL_BRUSELAS = "Bruselas";
    private static final String PAIS_ITALIA = "Italia";
    private static final String CAPITAL_ROMA = "Roma";

    private static final Path FICHERO_INICIAL = Paths.get(NOMBRE_FICHERO_INICIAL);
    private static final Path COPIA_DE_PRUEBA = Paths.get(NOMBRE_COPIA_DE_PRUEBA);

    private Main() {
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        Path fichero;
        if (args.length > SIN_ARGUMENTOS) {
            fichero = Paths.get(args[INDICE_ARGUMENTO_FICHERO]);
            if (!Files.isRegularFile(fichero) || !Files.isReadable(fichero)) {
                throw new IOException(String.format(ERROR_FICHERO_NO_DISPONIBLE, fichero));
            }
        } else {
            crearFicheroInicialSiEsNecesario();
            Files.copy(FICHERO_INICIAL, COPIA_DE_PRUEBA, StandardCopyOption.REPLACE_EXISTING);
            fichero = COPIA_DE_PRUEBA;
        }

        CoordinadorAcceso coordinador = new CoordinadorAcceso();
        ServicioCapitales servicio = new ServicioCapitales(
                coordinador, new RepositorioPaisCapital(fichero));

        Lector[] lectores = {
            new Lector(LECTOR_AUSTRIA, PAIS_AUSTRIA, servicio),
            new Lector(LECTOR_FRANCIA, PAIS_FRANCIA, servicio),
            new Lector(LECTOR_JAPON, PAIS_JAPON, servicio),
            new Lector(LECTOR_ESPANA, PAIS_ESPANA, servicio)
        };

        for (Lector lector : lectores) {
            lector.start();
        }

        Escritor[] escritores = {
            new Escritor(ESCRITOR_ESPANA, PAIS_ESPANA, CAPITAL_MADRID, servicio),
            new Escritor(ESCRITOR_BELGICA, PAIS_BELGICA, CAPITAL_BRUSELAS, servicio),
            new Escritor(ESCRITOR_ITALIA, PAIS_ITALIA, CAPITAL_ROMA, servicio)
        };

        for (Escritor escritor : escritores) {
            escritor.start();
        }
        for (Lector lector : lectores) {
            lector.join();
        }
        for (Escritor escritor : escritores) {
            escritor.join();
        }

        System.out.println(String.format(MENSAJE_FIN_PRUEBA, fichero.toAbsolutePath()));
    }

    private static void crearFicheroInicialSiEsNecesario() throws IOException {
        if (!Files.exists(FICHERO_INICIAL)) {
            String contenido = String.join(System.lineSeparator(), REGISTROS_INICIALES)
                    + System.lineSeparator();
            Files.write(FICHERO_INICIAL, contenido.getBytes(StandardCharsets.UTF_8));
        }
    }
}
