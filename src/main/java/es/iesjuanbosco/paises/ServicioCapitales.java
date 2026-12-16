package es.iesjuanbosco.paises;

import java.io.IOException;
import java.util.Optional;

public final class ServicioCapitales {
    private final CoordinadorAcceso coordinador;
    private final RepositorioPaisCapital repositorio;

    public ServicioCapitales(CoordinadorAcceso coordinador, RepositorioPaisCapital repositorio) {
        this.coordinador = coordinador;
        this.repositorio = repositorio;
    }

    public String buscarHastaEncontrar(String pais) throws IOException {
        while (true) {
            long versionObservada = coordinador.obtenerVersion();
            Optional<String> capital = coordinador.leer(() -> repositorio.buscarCapital(pais));
            if (capital.isPresent()) {
                return capital.get();
            }

            System.out.println(Thread.currentThread().getName()
                    + " no encuentra " + pais + "; espera una actualización.");
            coordinador.esperarActualizacion(versionObservada);
        }
    }

    public boolean agregarPais(String pais, String capital) throws IOException {
        return coordinador.escribir(() -> repositorio.agregarSiNoExiste(pais, capital));
    }
}
