package br.com.chefia.ai;

/** Lancada quando a chamada ao modelo de IA falha ou nao retorna conteudo. */
public class IaIndisponivelException extends RuntimeException {
    public IaIndisponivelException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
