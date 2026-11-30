package com.exemplo.rpg.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

/**
 * Lado "1" do relacionamento: uma Categoria possui N Itens.
 */
@Entity
@Table(name = "categorias")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O nome da categoria é obrigatório")
    @Size(min = 2, max = 50, message = "O nome da categoria deve ter entre 2 e 50 caracteres")
    @Column(nullable = false, unique = true, length = 50)
    private String nome;

    // Lado inverso (nao dono) do relacionamento; a FK fica na tabela "itens".
    @OneToMany(mappedBy = "categoria")
    private List<Item> itens = new ArrayList<>();

    protected Categoria() {
        // exigido pelo JPA
    }

    public Categoria(String nome) {
        this.nome = nome;
    }

    public Long getId() { return id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public List<Item> getItens() { return itens; }
}
