package br.com.chefia.ai;

import java.util.List;

/** Estrutura que a IA preenche ao gerar uma receita (saida estruturada do Spring AI). */
public record ReceitaGerada(
        String titulo,
        String descricao,
        String categoria,
        List<String> ingredientes,
        List<String> passos,
        Integer tempoPreparoMin,
        Integer porcoes) {
}
