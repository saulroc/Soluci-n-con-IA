package es.iesjuanbosco.paises;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public final class Main {
    private static final Path FICHERO_INICIAL = Paths.get("paises.txt");
    private static final Path COPIA_DE_PRUEBA = Paths.get("paises-prueba.txt");

    private Main() {
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        Path fichero;
        if (args.length > 0) {
            fichero = Paths.get(args[0]);
            if (!Files.isRegularFile(fichero) || !Files.isReadable(fichero)) {
                throw new IOException("El fichero indicado no existe o no se puede leer: " + fichero);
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
            new Lector("Lector-Austria", "Austria", servicio),
            new Lector("Lector-Francia", "Francia", servicio),
            new Lector("Lector-Japon", "Japon", servicio),
            new Lector("Lector-Espana", "España", servicio)
        };

        for (Lector lector : lectores) {
            lector.start();
        }

        Escritor[] escritores = {
            new Escritor("Escritor-Espana", "España", "Madrid", servicio),
            new Escritor("Escritor-Belgica", "Belgica", "Bruselas", servicio),
            new Escritor("Escritor-Italia", "Italia", "Roma", servicio)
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

        System.out.println("Prueba finalizada. Fichero utilizado: " + fichero.toAbsolutePath());
    }

    private static void crearFicheroInicialSiEsNecesario() throws IOException {
        if (!Files.exists(FICHERO_INICIAL)) {
            Files.write(
                    FICHERO_INICIAL,
                    ("Austria:Viena\n"
                            + "Francia:Paris\n"
                            + "Japon:Tokio\n"
                            + "Alemania:Berlin\n"
                            + "Portugal:Lisboa\n"
                            + "Italia:Roma\n").getBytes(StandardCharsets.UTF_8));
        }
    }
}
