package es.iesjuanbosco.paises;

import java.io.IOException;

public final class Lector extends Thread {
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
            System.out.println(getName() + " consulta " + pais + ": " + capital);
        } catch (IOException e) {
            System.err.println(getName() + " no pudo consultar el fichero: " + e.getMessage());
        }
    }
}
