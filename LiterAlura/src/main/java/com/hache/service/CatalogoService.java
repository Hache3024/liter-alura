package com.hache.service;

import com.hache.models.Author;
import com.hache.models.Autor;
import com.hache.models.Book;
import com.hache.models.GutendexResponse;
import com.hache.models.Libro;
import com.hache.repository.AutorRepository;
import com.hache.repository.LibroRepository;
import org.springframework.stereotype.Service;

import java.net.http.HttpResponse;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CatalogoService {
    private final GutendexService gutendexService;
    private final LibroRepository libroRepository;
    private final AutorRepository autorRepository;

    public CatalogoService(GutendexService gutendexService, LibroRepository libroRepository, AutorRepository autorRepository) {
        this.gutendexService = gutendexService;
        this.libroRepository = libroRepository;
        this.autorRepository = autorRepository;
    }

    public ResultadoBusquedaLibro buscarYGuardarPrimerLibroPorTitulo(String titulo) {
        HttpResponse<String> response = gutendexService.buscarRawPorTitulo(titulo);
        if (response.statusCode() != 200) {
            throw new RuntimeException("La API respondió con estado HTTP " + response.statusCode());
        }

        GutendexResponse gutendexResponse = gutendexService.parsearRespuesta(response.body());
        if (gutendexResponse.getResults() == null || gutendexResponse.getResults().isEmpty()) {
            throw new RuntimeException("No se encontró ningún libro para ese término");
        }

        Book primerResultado = gutendexResponse.getResults().get(0);
        String tituloLibro = primerResultado.getSafeTitle();

        Optional<Libro> libroExistente = libroRepository.findByTituloIgnoreCase(tituloLibro);
        if (libroExistente.isPresent()) {
            return new ResultadoBusquedaLibro(libroExistente.get(), false);
        }

        Author autorApi = primerResultado.getAuthors() == null || primerResultado.getAuthors().isEmpty()
                ? null
                : primerResultado.getAuthors().get(0);
        String nombreAutor = autorApi == null ? "Autor no disponible" : autorApi.getSafeName();
        Integer nacimiento = autorApi == null ? null : autorApi.getBirthYear();
        Integer fallecimiento = autorApi == null ? null : autorApi.getDeathYear();

        Autor autor = autorRepository.findByNombreIgnoreCase(nombreAutor)
                .orElseGet(() -> autorRepository.save(new Autor(nombreAutor, nacimiento, fallecimiento)));

        Libro libro = new Libro(
                tituloLibro,
                autor,
                primerResultado.getPrimaryLanguage(),
                primerResultado.getDownloadCount() == null ? 0 : primerResultado.getDownloadCount()
        );

        Libro guardado = libroRepository.save(libro);
        return new ResultadoBusquedaLibro(guardado, true);
    }

    public List<Libro> listarTodosLosLibros() {
        return libroRepository.findAll();
    }

    public List<Libro> listarLibrosPorIdioma(String idioma) {
        return libroRepository.findByIdiomaIgnoreCase(idioma);
    }

    public long contarLibrosPorIdioma(String idioma) {
        return libroRepository.countByIdiomaIgnoreCase(idioma);
    }

    public Map<String, Long> contarLibrosPorIdiomas(List<String> idiomas) {
        return idiomas.stream()
                .collect(Collectors.toMap(
                        idioma -> idioma,
                        libroRepository::countByIdiomaIgnoreCase,
                        (valorA, valorB) -> valorA,
                        LinkedHashMap::new
                ));
    }

    public List<Autor> listarAutores() {
        return autorRepository.findAll();
    }

    public List<Autor> listarAutoresVivosEnAnio(int anio) {
        return autorRepository
                .findByAnioNacimientoLessThanEqualAndAnioFallecimientoGreaterThanEqualOrAnioNacimientoLessThanEqualAndAnioFallecimientoIsNull(
                        anio, anio, anio
                );
    }
}
