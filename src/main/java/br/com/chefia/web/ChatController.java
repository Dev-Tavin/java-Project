package br.com.chefia.web;

import br.com.chefia.ai.ChefIaService;
import br.com.chefia.repository.MensagemChatRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/chat")
public class ChatController {

    private final ChefIaService chefIa;
    private final MensagemChatRepository mensagens;

    public ChatController(ChefIaService chefIa, MensagemChatRepository mensagens) {
        this.chefIa = chefIa;
        this.mensagens = mensagens;
    }

    @GetMapping
    public String chat(Model model) {
        model.addAttribute("mensagens", mensagens.findAllByOrderByIdAsc());
        return "chat";
    }

    @PostMapping
    public String enviar(@RequestParam String pergunta) {
        if (!pergunta.isBlank()) {
            chefIa.conversar(pergunta.trim());
        }
        return "redirect:/chat#fim";
    }

    @PostMapping("/limpar")
    public String limpar() {
        chefIa.limparConversa();
        return "redirect:/chat";
    }
}
