package es.iesjuanbosco.paises;

import java.io.IOException;

public final class Escritor extends Thread {
    private static final String MENSAJE_PAIS_AGREGADO = "%s añade %s:%s";
    private static final String MENSAJE_PAIS_EXISTENTE = "%s no añade %s: ya existe.";
    private static final String ERROR_ESCRITURA = "%s no pudo modificar el fichero: %s";

    private final ServicioCapitales servicio;
    private final String pais;
    private final String capital;

    public Escritor(String nombre, String pais, String capital, ServicioCapitales servicio) {
        super(nombre);
        this.pais = pais;
        this.capital = capital;
        this.servicio = servicio;
    }

    @Override
    public void run() {
        try {
            boolean agregado = servicio.agregarPais(pais, capital);
            if (agregado) {
                System.out.println(String.format(MENSAJE_PAIS_AGREGADO, getName(), pais, capital));
            } else {
                System.out.println(String.format(MENSAJE_PAIS_EXISTENTE, getName(), pais));
            }
        } catch (IOException e) {
            System.err.println(String.format(ERROR_ESCRITURA, getName(), e.getMessage()));
        }
    }
}
