package br.com.chefia.web;

import br.com.chefia.ai.IaIndisponivelException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/** Mostra uma pagina amigavel quando a IA falha (ex.: chave nao configurada). */
@ControllerAdvice
public class ErroHandler {

    @ExceptionHandler(IaIndisponivelException.class)
    public String iaIndisponivel(IaIndisponivelException e, Model model) {
        model.addAttribute("mensagem", e.getMessage());
        return "erro-ia";
    }
}
