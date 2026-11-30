package br.com.chefia.ai;

/** Dados do formulario "Gerar receita com IA". */
public class PedidoReceita {

    private String ingredientes;
    private String restricoes;
    private String categoria;
    private Integer tempoMaximoMin;
    private Integer porcoes = 2;

    public String getIngredientes() { return ingredientes; }
    public void setIngredientes(String ingredientes) { this.ingredientes = ingredientes; }
    public String getRestricoes() { return restricoes; }
    public void setRestricoes(String restricoes) { this.restricoes = restricoes; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public Integer getTempoMaximoMin() { return tempoMaximoMin; }
    public void setTempoMaximoMin(Integer tempoMaximoMin) { this.tempoMaximoMin = tempoMaximoMin; }
    public Integer getPorcoes() { return porcoes; }
    public void setPorcoes(Integer porcoes) { this.porcoes = porcoes; }
}
