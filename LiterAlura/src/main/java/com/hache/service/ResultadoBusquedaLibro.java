package com.hache.service;

import com.hache.models.Libro;

public record ResultadoBusquedaLibro(Libro libro, boolean nuevo) {
}
