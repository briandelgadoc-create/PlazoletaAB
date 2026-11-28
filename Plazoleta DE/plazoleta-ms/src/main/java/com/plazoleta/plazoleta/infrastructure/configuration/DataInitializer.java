package com.plazoleta.plazoleta.infrastructure.configuration;

import com.plazoleta.plazoleta.infrastructure.out.jpa.entity.CategoriaEntity;
import com.plazoleta.plazoleta.infrastructure.out.jpa.repository.CategoriaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/** Al arrancar crea las categorías base si la tabla está vacía. */
@Component
public class DataInitializer implements CommandLineRunner {

    private final CategoriaRepository categoriaRepository;

    public DataInitializer(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    public void run(String... args) {
        if (categoriaRepository.count() > 0) return;
        List<String[]> categorias = List.of(
                new String[]{"Entradas", "Platos para empezar"},
                new String[]{"Platos fuertes", "Platos principales"},
                new String[]{"Postres", "Dulces y postres"},
                new String[]{"Bebidas", "Jugos, gaseosas y bebidas"});
        for (String[] datos : categorias) {
            CategoriaEntity categoria = new CategoriaEntity();
            categoria.setNombre(datos[0]);
            categoria.setDescripcion(datos[1]);
            categoriaRepository.save(categoria);
        }
    }
}
