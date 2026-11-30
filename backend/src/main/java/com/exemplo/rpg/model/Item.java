package com.exemplo.rpg.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * Lado "N" do relacionamento: cada Item pertence a exatamente uma Categoria
 * (coluna categoria_id, chave estrangeira NOT NULL).
 */
@Entity
@Table(name = "itens")
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O nome é obrigatório")
    @Size(min = 2, max = 100, message = "O nome deve ter entre 2 e 100 caracteres")
    @Column(nullable = false, unique = true, length = 100)
    private String nome;

    @NotNull(message = "A raridade é obrigatória (COMUM, INCOMUM, RARO, EPICO ou LENDARIO)")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Raridade raridade;

    @NotNull(message = "O preço é obrigatório")
    @DecimalMin(value = "0.0", message = "O preço não pode ser negativo")
    @Digits(integer = 10, fraction = 2, message = "O preço deve ter no máximo 10 inteiros e 2 decimais")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal preco;

    @Min(value = 1, message = "O nível mínimo deve ser no mínimo 1")
    @Max(value = 100, message = "O nível mínimo deve ser no máximo 100")
    @Column(nullable = false)
    private Integer nivelMinimo = 1;

    @NotNull(message = "A categoria é obrigatória")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_item_categoria"))
    private Categoria categoria;

    public Long getId() { return id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public Raridade getRaridade() { return raridade; }
    public void setRaridade(Raridade raridade) { this.raridade = raridade; }

    public BigDecimal getPreco() { return preco; }
    public void setPreco(BigDecimal preco) { this.preco = preco; }

    public Integer getNivelMinimo() { return nivelMinimo; }
    public void setNivelMinimo(Integer nivelMinimo) { this.nivelMinimo = nivelMinimo; }

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
}
