package com.exemplo.rpg.config;

import com.exemplo.rpg.model.Categoria;
import com.exemplo.rpg.repository.CategoriaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/** Popula as categorias na primeira execucao (so se a tabela estiver vazia). */
@Component
public class DataLoader implements CommandLineRunner {

    private final CategoriaRepository categoriaRepository;

    public DataLoader(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    public void run(String... args) {
        if (categoriaRepository.count() == 0) {
            categoriaRepository.saveAll(List.of(
                    new Categoria("Arma"),
                    new Categoria("Armadura"),
                    new Categoria("Poção"),
                    new Categoria("Acessório"),
                    new Categoria("Material")));
        }
    }
}
