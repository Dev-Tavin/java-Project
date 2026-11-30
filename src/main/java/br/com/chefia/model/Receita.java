package br.com.chefia.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Entity
@Table(name = "receitas")
public class Receita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Informe o título")
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String titulo;

    @Size(max = 500)
    @Column(length = 500)
    private String descricao;

    @NotBlank(message = "Informe a categoria")
    @Column(nullable = false, length = 40)
    private String categoria;

    @NotBlank(message = "Informe os ingredientes")
    @Size(max = 4000)
    @Column(nullable = false, length = 4000)
    private String ingredientes;

    @NotBlank(message = "Informe o modo de preparo")
    @Size(max = 10000)
    @Column(nullable = false, length = 10000)
    private String modoPreparo;

    @Min(value = 1, message = "Mínimo de 1 minuto")
    @Max(value = 1440, message = "Máximo de 1440 minutos")
    private Integer tempoPreparoMin;

    @Min(value = 1, message = "Mínimo de 1 porção")
    @Max(value = 100, message = "Máximo de 100 porções")
    private Integer porcoes;

    private boolean favorita;

    /** Indica se a receita foi criada pela IA. */
    private boolean geradaPorIa;

    /** Dicas e variações sugeridas pela IA (texto). */
    @Lob
    private String sugestoesIa;

    /** Estimativa nutricional por porção, calculada pela IA. */
    private Integer kcalPorcao;
    private Double proteinasG;
    private Double carboidratosG;
    private Double gordurasG;
    @Column(length = 1000)
    private String observacoesNutricionais;

    private LocalDateTime criadoEm;
    private LocalDateTime atualizadoEm;

    @PrePersist
    void prePersist() {
        criadoEm = LocalDateTime.now();
        atualizadoEm = criadoEm;
    }

    @PreUpdate
    void preUpdate() {
        atualizadoEm = LocalDateTime.now();
    }

    public List<String> getListaIngredientes() {
        if (ingredientes == null) return List.of();
        return Arrays.stream(ingredientes.split("\\R"))
                .map(String::trim)
                .map(s -> s.replaceFirst("^[-•*]\\s*", ""))
                .filter(s -> !s.isBlank())
                .toList();
    }

    public boolean isTemNutricao() {
        return kcalPorcao != null;
    }

    // ===== getters e setters =====

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public String getIngredientes() { return ingredientes; }
    public void setIngredientes(String ingredientes) { this.ingredientes = ingredientes; }
    public String getModoPreparo() { return modoPreparo; }
    public void setModoPreparo(String modoPreparo) { this.modoPreparo = modoPreparo; }
    public Integer getTempoPreparoMin() { return tempoPreparoMin; }
    public void setTempoPreparoMin(Integer tempoPreparoMin) { this.tempoPreparoMin = tempoPreparoMin; }
    public Integer getPorcoes() { return porcoes; }
    public void setPorcoes(Integer porcoes) { this.porcoes = porcoes; }
    public boolean isFavorita() { return favorita; }
    public void setFavorita(boolean favorita) { this.favorita = favorita; }
    public boolean isGeradaPorIa() { return geradaPorIa; }
    public void setGeradaPorIa(boolean geradaPorIa) { this.geradaPorIa = geradaPorIa; }
    public String getSugestoesIa() { return sugestoesIa; }
    public void setSugestoesIa(String sugestoesIa) { this.sugestoesIa = sugestoesIa; }
    public Integer getKcalPorcao() { return kcalPorcao; }
    public void setKcalPorcao(Integer kcalPorcao) { this.kcalPorcao = kcalPorcao; }
    public Double getProteinasG() { return proteinasG; }
    public void setProteinasG(Double proteinasG) { this.proteinasG = proteinasG; }
    public Double getCarboidratosG() { return carboidratosG; }
    public void setCarboidratosG(Double carboidratosG) { this.carboidratosG = carboidratosG; }
    public Double getGordurasG() { return gordurasG; }
    public void setGordurasG(Double gordurasG) { this.gordurasG = gordurasG; }
    public String getObservacoesNutricionais() { return observacoesNutricionais; }
    public void setObservacoesNutricionais(String o) { this.observacoesNutricionais = o; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public LocalDateTime getAtualizadoEm() { return atualizadoEm; }
}
