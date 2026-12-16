package es.iesjuanbosco.paises;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SeekableByteChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Optional;

public final class RepositorioPaisCapital {
    private final Path fichero;

    public RepositorioPaisCapital(Path fichero) {
        this.fichero = fichero;
    }

    public Optional<String> buscarCapital(String pais) throws IOException {
        try (BufferedReader lector = Files.newBufferedReader(fichero, StandardCharsets.UTF_8)) {
            String linea;
            int numeroLinea = 0;
            while ((linea = lector.readLine()) != null) {
                numeroLinea++;
                if (linea.trim().isEmpty()) {
                    continue;
                }

                int separador = linea.indexOf(':');
                if (separador < 0) {
                    throw new IOException("Formato incorrecto en la línea " + numeroLinea
                            + " del fichero " + fichero + ".");
                }

                String paisGuardado = linea.substring(0, separador).trim();
                if (paisGuardado.equalsIgnoreCase(pais.trim())) {
                    return Optional.of(linea.substring(separador + 1).trim());
                }
            }
        }
        return Optional.empty();
    }

    public boolean agregarSiNoExiste(String pais, String capital) throws IOException {
        if (buscarCapital(pais).isPresent()) {
            return false;
        }

        try (BufferedWriter escritor = Files.newBufferedWriter(
                fichero,
                StandardCharsets.UTF_8,
                StandardOpenOption.WRITE,
                StandardOpenOption.APPEND)) {
            if (Files.size(fichero) > 0 && !terminaEnSaltoDeLinea()) {
                escritor.newLine();
            }
            escritor.write(pais.trim());
            escritor.write(':');
            escritor.write(capital.trim());
            escritor.newLine();
        }
        return true;
    }

    private boolean terminaEnSaltoDeLinea() throws IOException {
        long tamano = Files.size(fichero);
        if (tamano == 0) {
            return true;
        }

        try (SeekableByteChannel canal = Files.newByteChannel(fichero, StandardOpenOption.READ)) {
            canal.position(tamano - 1);
            ByteBuffer ultimoByte = ByteBuffer.allocate(1);
            canal.read(ultimoByte);
            return ultimoByte.array()[0] == '\n';
        }
    }
}
