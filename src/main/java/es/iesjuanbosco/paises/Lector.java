package es.iesjuanbosco.paises;

import java.io.IOException;

public final class Lector extends Thread {
    private static final String MENSAJE_CAPITAL_ENCONTRADA = "%s consulta %s: %s";
    private static final String ERROR_CONSULTA = "%s no pudo consultar el fichero: %s";

    private final ServicioCapitales servicio;
    private final String pais;

    public Lector(String nombre, String pais, ServicioCapitales servicio) {
        super(nombre);
        this.pais = pais;
        this.servicio = servicio;
    }

    @Override
    public void run() {
        try {
            String capital = servicio.buscarHastaEncontrar(pais);
            System.out.println(String.format(MENSAJE_CAPITAL_ENCONTRADA, getName(), pais, capital));
        } catch (IOException e) {
            System.err.println(String.format(ERROR_CONSULTA, getName(), e.getMessage()));
        }
    }
}
