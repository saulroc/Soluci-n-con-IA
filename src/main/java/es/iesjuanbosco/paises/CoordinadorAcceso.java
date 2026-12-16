package es.iesjuanbosco.paises;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;

/**
 * Coordina el acceso compartido al fichero utilizando exclusivamente semáforos.
 */
public final class CoordinadorAcceso {
    // El turno impide que nuevos lectores adelanten a un escritor que ya está esperando.
    private final Semaphore turno = new Semaphore(1, true);
    private final Semaphore ficheroLibre = new Semaphore(1, true);
    private final Semaphore mutexLectores = new Semaphore(1, true);
    private final Semaphore limiteLectores = new Semaphore(4, true);
    private final Semaphore mutexActualizaciones = new Semaphore(1, true);
    // Un semáforo por lector evita que un aviso de actualización despierte al lector equivocado.
    private final List<Semaphore> lectoresEnEspera = new ArrayList<>();

    private int lectoresActivos;
    private long version;

    public <T> T leer(Operacion<T> operacion) throws IOException {
        limiteLectores.acquireUninterruptibly();
        turno.acquireUninterruptibly();
        turno.release();

        boolean accesoRegistrado = false;
        try {
            mutexLectores.acquireUninterruptibly();
            try {
                lectoresActivos++;
                if (lectoresActivos == 1) {
                    ficheroLibre.acquireUninterruptibly();
                }
                accesoRegistrado = true;
            } finally {
                mutexLectores.release();
            }

            return operacion.ejecutar();
        } finally {
            if (accesoRegistrado) {
                mutexLectores.acquireUninterruptibly();
                try {
                    lectoresActivos--;
                    if (lectoresActivos == 0) {
                        ficheroLibre.release();
                    }
                } finally {
                    mutexLectores.release();
                }
            }
            limiteLectores.release();
        }
    }

    public boolean escribir(Operacion<Boolean> operacion) throws IOException {
        turno.acquireUninterruptibly();
        try {
            ficheroLibre.acquireUninterruptibly();
            try {
                boolean modificado = operacion.ejecutar();
                if (modificado) {
                    notificarActualizacion();
                }
                return modificado;
            } finally {
                ficheroLibre.release();
            }
        } finally {
            turno.release();
        }
    }

    public long obtenerVersion() {
        mutexActualizaciones.acquireUninterruptibly();
        try {
            return version;
        } finally {
            mutexActualizaciones.release();
        }
    }

    public void esperarActualizacion(long versionObservada) {
        Semaphore avisoActualizacion = new Semaphore(0);

        mutexActualizaciones.acquireUninterruptibly();
        try {
            if (version != versionObservada) {
                return;
            }
            lectoresEnEspera.add(avisoActualizacion);
        } finally {
            mutexActualizaciones.release();
        }

        avisoActualizacion.acquireUninterruptibly();
    }

    private void notificarActualizacion() {
        mutexActualizaciones.acquireUninterruptibly();
        try {
            version++;
            for (Semaphore aviso : lectoresEnEspera) {
                aviso.release();
            }
            lectoresEnEspera.clear();
        } finally {
            mutexActualizaciones.release();
        }
    }

    @FunctionalInterface
    public interface Operacion<T> {
        T ejecutar() throws IOException;
    }
}
