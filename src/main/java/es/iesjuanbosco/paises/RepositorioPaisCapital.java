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
    private static final char SEPARADOR_PAIS_CAPITAL = ':';
    private static final char SALTO_LINEA_UNIX = '\n';
    private static final int SEPARADOR_NO_ENCONTRADO = -1;
    private static final int INDICE_INICIAL = 0;
    private static final int NUMERO_LINEA_INICIAL = 0;
    private static final int DESPLAZAMIENTO_TRAS_SEPARADOR = 1;
    private static final int TAMANO_BYTE = 1;
    private static final int POSICION_ULTIMO_BYTE = 1;
    private static final long FICHERO_VACIO = 0L;
    private static final String ERROR_FORMATO_LINEA =
            "Formato incorrecto en la línea %d del fichero %s.";

    private final Path fichero;

    public RepositorioPaisCapital(Path fichero) {
        this.fichero = fichero;
    }

    public Optional<String> buscarCapital(String pais) throws IOException {
        try (BufferedReader lector = Files.newBufferedReader(fichero, StandardCharsets.UTF_8)) {
            String linea;
            int numeroLinea = NUMERO_LINEA_INICIAL;
            while ((linea = lector.readLine()) != null) {
                numeroLinea++;
                if (linea.trim().isEmpty()) {
                    continue;
                }

                int separador = linea.indexOf(SEPARADOR_PAIS_CAPITAL);
                if (separador == SEPARADOR_NO_ENCONTRADO) {
                    throw new IOException(
                            String.format(ERROR_FORMATO_LINEA, numeroLinea, fichero));
                }

                String paisGuardado = linea.substring(INDICE_INICIAL, separador).trim();
                if (paisGuardado.equalsIgnoreCase(pais.trim())) {
                    return Optional.of(
                            linea.substring(separador + DESPLAZAMIENTO_TRAS_SEPARADOR).trim());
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
            if (Files.size(fichero) > FICHERO_VACIO && !terminaEnSaltoDeLinea()) {
                escritor.newLine();
            }
            escritor.write(pais.trim());
            escritor.write(SEPARADOR_PAIS_CAPITAL);
            escritor.write(capital.trim());
            escritor.newLine();
        }
        return true;
    }

    private boolean terminaEnSaltoDeLinea() throws IOException {
        long tamano = Files.size(fichero);
        if (tamano == FICHERO_VACIO) {
            return true;
        }

        try (SeekableByteChannel canal = Files.newByteChannel(fichero, StandardOpenOption.READ)) {
            canal.position(tamano - POSICION_ULTIMO_BYTE);
            ByteBuffer ultimoByte = ByteBuffer.allocate(TAMANO_BYTE);
            canal.read(ultimoByte);
            return ultimoByte.array()[INDICE_INICIAL] == SALTO_LINEA_UNIX;
        }
    }
}
