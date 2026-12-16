package es.iesjuanbosco.paises;

import java.io.IOException;

public final class Escritor extends Thread {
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
                System.out.println(getName() + " añade " + pais + ":" + capital);
            } else {
                System.out.println(getName() + " no añade " + pais + ": ya existe.");
            }
        } catch (IOException e) {
            System.err.println(getName() + " no pudo modificar el fichero: " + e.getMessage());
        }
    }
}
