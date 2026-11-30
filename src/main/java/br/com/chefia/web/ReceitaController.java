package br.com.chefia.web;

import br.com.chefia.ai.ChefIaService;
import br.com.chefia.ai.InfoNutricional;
import br.com.chefia.ai.PedidoReceita;
import br.com.chefia.ai.ReceitaGerada;
import br.com.chefia.model.Receita;
import br.com.chefia.repository.ReceitaRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.stream.Collectors;

@Controller
@RequestMapping("/receitas")
public class ReceitaController {

    private final ReceitaRepository repository;
    private final ChefIaService chefIa;

    public ReceitaController(ReceitaRepository repository, ChefIaService chefIa) {
        this.repository = repository;
        this.chefIa = chefIa;
    }

    @ModelAttribute("categorias")
    public java.util.List<String> categorias() {
        return ChefIaService.CATEGORIAS;
    }

    // ===== CRUD =====

    @GetMapping
    public String listar(@RequestParam(required = false) String q,
                         @RequestParam(required = false) String categoria,
                         @RequestParam(defaultValue = "false") boolean favoritas,
                         Model model) {
        String termo = (q == null || q.isBlank()) ? null : q.trim();
        String cat = (categoria == null || categoria.isBlank()) ? null : categoria;
        model.addAttribute("receitas", repository.buscar(termo, cat, favoritas));
        model.addAttribute("q", q);
        model.addAttribute("categoriaSel", categoria);
        model.addAttribute("favoritas", favoritas);
        return "receitas/lista";
    }

    @GetMapping("/{id}")
    public String detalhe(@PathVariable Long id, Model model) {
        model.addAttribute("receita", buscar(id));
        return "receitas/detalhe";
    }

    @GetMapping("/nova")
    public String nova(Model model) {
        Receita r = new Receita();
        r.setPorcoes(2);
        model.addAttribute("receita", r);
        return "receitas/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("receita", buscar(id));
        return "receitas/form";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("receita") Receita form, BindingResult result,
                         RedirectAttributes ra) {
        if (result.hasErrors()) {
            return "receitas/form";
        }
        Receita receita = form.getId() == null ? new Receita() : buscar(form.getId());
        boolean mudouConteudo = form.getId() != null
                && (!form.getIngredientes().equals(receita.getIngredientes())
                || !form.getModoPreparo().equals(receita.getModoPreparo()));

        receita.setTitulo(form.getTitulo());
        receita.setDescricao(form.getDescricao());
        receita.setCategoria(form.getCategoria());
        receita.setIngredientes(form.getIngredientes());
        receita.setModoPreparo(form.getModoPreparo());
        receita.setTempoPreparoMin(form.getTempoPreparoMin());
        receita.setPorcoes(form.getPorcoes());
        receita.setFavorita(form.isFavorita());
        if (form.getId() == null) {
            receita.setGeradaPorIa(form.isGeradaPorIa());
        }
        if (mudouConteudo) {
            // análises antigas da IA não valem mais para a receita alterada
            receita.setSugestoesIa(null);
            receita.setKcalPorcao(null);
        }
        receita = repository.save(receita);
        ra.addFlashAttribute("sucesso", "Receita salva com sucesso!");
        return "redirect:/receitas/" + receita.getId();
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes ra) {
        repository.delete(buscar(id));
        ra.addFlashAttribute("sucesso", "Receita excluída.");
        return "redirect:/receitas";
    }

    @PostMapping("/{id}/favorita")
    public String alternarFavorita(@PathVariable Long id) {
        Receita r = buscar(id);
        r.setFavorita(!r.isFavorita());
        repository.save(r);
        return "redirect:/receitas/" + id;
    }

    // ===== Funcionalidades com GenAI =====

    @GetMapping("/gerar")
    public String gerarForm(Model model) {
        model.addAttribute("pedido", new PedidoReceita());
        return "receitas/gerar";
    }

    /** Gera a receita com IA e abre o formulário já preenchido para o usuário revisar e salvar. */
    @PostMapping("/gerar")
    public String gerar(@ModelAttribute("pedido") PedidoReceita pedido, Model model) {
        if (pedido.getIngredientes() == null || pedido.getIngredientes().isBlank()) {
            model.addAttribute("erro", "Informe ao menos um ingrediente.");
            return "receitas/gerar";
        }
        ReceitaGerada g = chefIa.gerarReceita(pedido);

        Receita r = new Receita();
        r.setTitulo(g.titulo());
        r.setDescricao(g.descricao());
        r.setCategoria(ChefIaService.CATEGORIAS.contains(g.categoria()) ? g.categoria() : "Prato principal");
        r.setIngredientes(g.ingredientes() == null ? "" : String.join("\n", g.ingredientes()));
        r.setModoPreparo(g.passos() == null ? "" : g.passos().stream().collect(Collectors.joining("\n")));
        r.setTempoPreparoMin(g.tempoPreparoMin());
        r.setPorcoes(g.porcoes());
        r.setGeradaPorIa(true);

        model.addAttribute("receita", r);
        model.addAttribute("info", "Receita criada pelo Chef IA! Revise, ajuste o que quiser e clique em Salvar.");
        return "receitas/form";
    }

    @PostMapping("/{id}/dicas")
    public String dicas(@PathVariable Long id, RedirectAttributes ra) {
        Receita r = buscar(id);
        r.setSugestoesIa(chefIa.sugerirDicas(r));
        repository.save(r);
        ra.addFlashAttribute("sucesso", "O Chef IA analisou sua receita.");
        return "redirect:/receitas/" + id + "#dicas";
    }

    @PostMapping("/{id}/nutricao")
    public String nutricao(@PathVariable Long id, RedirectAttributes ra) {
        Receita r = buscar(id);
        InfoNutricional n = chefIa.estimarNutricao(r);
        r.setKcalPorcao(n.kcalPorcao());
        r.setProteinasG(n.proteinasG());
        r.setCarboidratosG(n.carboidratosG());
        r.setGordurasG(n.gordurasG());
        r.setObservacoesNutricionais(n.observacoes());
        repository.save(r);
        ra.addFlashAttribute("sucesso", "Estimativa nutricional calculada.");
        return "redirect:/receitas/" + id + "#nutricao";
    }

    private Receita buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Receita não encontrada"));
    }
}
