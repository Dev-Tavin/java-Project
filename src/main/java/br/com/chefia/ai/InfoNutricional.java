package br.com.chefia.ai;

/** Estimativa nutricional por porcao, gerada pela IA (saida estruturada). */
public record InfoNutricional(
        Integer kcalPorcao,
        Double proteinasG,
        Double carboidratosG,
        Double gordurasG,
        String observacoes) {
}
