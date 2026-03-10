package com.hache.principal;

import com.hache.models.Autor;
import com.hache.models.Libro;
import com.hache.service.CatalogoService;
import com.hache.service.ResultadoBusquedaLibro;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

@SpringBootApplication(scanBasePackages = "com.hache")
@EnableJpaRepositories(basePackages = "com.hache.repository")
@EntityScan(basePackages = "com.hache.models")
public class Main implements CommandLineRunner {
    private final CatalogoService catalogoService;
    private final Scanner scanner = new Scanner(System.in);

    public Main(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }

    @Override
    public void run(String... args) {
        mostrarMenu();
    }

    private void mostrarMenu() {
        boolean continuar = true;
        System.out.println("=== LiterAlura - Catálogo de Libros ===");

        while (continuar) {
            System.out.println("\nSeleccione una opción:");
            System.out.println("1 - Buscar libro por título y guardar");
            System.out.println("2 - Listar todos los libros buscados");
            System.out.println("3 - Listar libros por idioma");
            System.out.println("4 - Listar autores");
            System.out.println("5 - Listar autores vivos en determinado año");
            System.out.println("6 - Exhibir cantidad de libros por idioma");
            System.out.println("0 - Salir");
            System.out.print("Opción: ");

            int opcion = leerOpcionNumerica();

            switch (opcion) {
                case 1 -> buscarLibroPorTitulo();
                case 2 -> listarTodosLosLibros();
                case 3 -> listarPorIdioma();
                case 4 -> listarAutores();
                case 5 -> listarAutoresVivosPorAnio();
                case 6 -> exhibirCantidadLibrosPorIdioma();
                case 0 -> {
                    continuar = false;
                    System.out.println("Aplicación finalizada.");
                }
                default -> System.out.println("Opción inválida. Selecciona una opción del menú.");
            }
        }
    }

    private int leerOpcionNumerica() {
        String entrada = scanner.nextLine().trim();
        try {
            return Integer.parseInt(entrada);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void buscarLibroPorTitulo() {
        System.out.print("Ingresa el título del libro: ");
        String titulo = scanner.nextLine().trim();

        if (titulo.isEmpty()) {
            System.out.println("Debes ingresar un título válido.");
            return;
        }

        try {
            ResultadoBusquedaLibro resultado = catalogoService.buscarYGuardarPrimerLibroPorTitulo(titulo);
            Libro libro = resultado.libro();
            if (resultado.nuevo()) {
                System.out.println("Libro guardado correctamente en el catálogo:");
            } else {
                System.out.println("El libro ya existía en el catálogo:");
            }
            mostrarLibro(libro, 1);
        } catch (RuntimeException e) {
            System.out.println("No fue posible completar la búsqueda: " + e.getMessage());
        }
    }

    private void listarTodosLosLibros() {
        List<Libro> libros = catalogoService.listarTodosLosLibros();
        if (libros.isEmpty()) {
            System.out.println("No hay libros registrados en el catálogo.");
            return;
        }

        System.out.println("--- Libros registrados ---");
        for (int i = 0; i < libros.size(); i++) {
            mostrarLibro(libros.get(i), i + 1);
        }
    }

    private void listarPorIdioma() {
        System.out.print("Ingresa el idioma (ej: en, es, fr, pt): ");
        String idioma = scanner.nextLine().trim();

        if (idioma.isEmpty()) {
            System.out.println("Debes ingresar un idioma válido.");
            return;
        }

        List<Libro> libros = catalogoService.listarLibrosPorIdioma(idioma);
        if (libros.isEmpty()) {
            System.out.println("No se encontraron libros para el idioma: " + idioma);
            return;
        }

        System.out.println("--- Libros en idioma " + idioma + " ---");
        for (int i = 0; i < libros.size(); i++) {
            mostrarLibro(libros.get(i), i + 1);
        }
    }

    private void mostrarLibro(Libro libro, int indice) {
        System.out.printf(
                "%d. %s - %s | idioma: %s | descargas: %d%n",
                indice,
                libro.getTitulo(),
                libro.getAutor().getNombre(),
                libro.getIdioma(),
                libro.getNumeroDescargas()
        );
    }

    private void listarAutores() {
        List<Autor> autores = catalogoService.listarAutores();
        if (autores.isEmpty()) {
            System.out.println("No hay autores registrados en el catálogo.");
            return;
        }

        System.out.println("--- Autores registrados ---");
        for (int i = 0; i < autores.size(); i++) {
            mostrarAutor(autores.get(i), i + 1);
        }
    }

    private void listarAutoresVivosPorAnio() {
        System.out.print("Ingresa el año para consultar autores vivos: ");
        Integer anio = leerAnioValido(scanner.nextLine().trim());
        if (anio == null) return;

        List<Autor> autores = catalogoService.listarAutoresVivosEnAnio(anio);
        if (autores.isEmpty()) {
            System.out.println("No se encontraron autores vivos en el año " + anio + ".");
            return;
        }

        System.out.println("--- Autores vivos en " + anio + " ---");
        for (int i = 0; i < autores.size(); i++) {
            mostrarAutor(autores.get(i), i + 1);
        }
    }

    private void mostrarAutor(Autor autor, int indice) {
        System.out.printf(
                "%d. %s | nacimiento: %s | fallecimiento: %s%n",
                indice,
                autor.getNombre(),
                autor.getAnioNacimiento() == null ? "desconocido" : autor.getAnioNacimiento(),
                autor.getAnioFallecimiento() == null ? "N/A" : autor.getAnioFallecimiento()
        );
    }

    private void exhibirCantidadLibrosPorIdioma() {
        Map<Integer, String> opciones = new LinkedHashMap<>();
        opciones.put(1, "en");
        opciones.put(2, "es");
        opciones.put(3, "resumen");

        System.out.println("Selecciona idioma para estadísticas:");
        System.out.println("1 - Inglés (en)");
        System.out.println("2 - Español (es)");
        System.out.println("3 - Resumen en + es");
        System.out.print("Opción: ");

        int opcion = leerOpcionNumerica();
        String idiomaSeleccionado = opciones.get(opcion);

        if (idiomaSeleccionado == null) {
            System.out.println("Opción inválida para estadísticas de idioma.");
            return;
        }

        if ("resumen".equals(idiomaSeleccionado)) {
            List<String> idiomas = List.of("en", "es");
            Map<String, Long> conteos = catalogoService.contarLibrosPorIdiomas(idiomas);
            System.out.println("--- Cantidad de libros por idioma ---");
            conteos.forEach((idioma, cantidad) ->
                    System.out.printf("Idioma %s: %d libros%n", idioma, cantidad)
            );
            return;
        }

        long cantidad = catalogoService.contarLibrosPorIdioma(idiomaSeleccionado);
        System.out.printf("Cantidad de libros en idioma %s: %d%n", idiomaSeleccionado, cantidad);
    }

    private Integer leerAnioValido(String entradaAnio) {
        int anio;
        try {
            anio = Integer.parseInt(entradaAnio);
        } catch (NumberFormatException e) {
            System.out.println("Debes ingresar un año numérico válido.");
            return null;
        }

        if (anio <= 0) {
            System.out.println("El año debe ser mayor que cero.");
            return null;
        }
        return anio;
    }
}
