package br.com.chefia.ai;

import br.com.chefia.model.Receita;
import br.com.chefia.repository.ReceitaRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Ferramentas (tool calling) que o Chef IA pode chamar durante o chat
 * para consultar o banco de receitas do usuario.
 */
@Component
public class ReceitaTools {

    private final ReceitaRepository repository;

    public ReceitaTools(ReceitaRepository repository) {
        this.repository = repository;
    }

    @Tool(description = "Busca receitas salvas no livro de receitas do usuario por um termo "
            + "(nome ou ingrediente). Retorna id, titulo, categoria e tempo. Use termo vazio para listar todas.")
    public List<String> buscarReceitas(
            @ToolParam(description = "Termo de busca, ex.: 'frango' ou 'bolo'. Pode ser vazio.", required = false)
            String termo) {
        String t = (termo == null || termo.isBlank()) ? null : termo.trim();
        return repository.buscar(t, null, false).stream()
                .limit(30)
                .map(r -> "id=%d | %s | %s | %s min | favorita=%s".formatted(
                        r.getId(), r.getTitulo(), r.getCategoria(),
                        r.getTempoPreparoMin() == null ? "?" : r.getTempoPreparoMin(), r.isFavorita()))
                .toList();
    }

    @Tool(description = "Retorna os detalhes completos (ingredientes e modo de preparo) de uma receita salva, pelo id.")
    public String detalharReceita(@ToolParam(description = "Id da receita") Long id) {
        return repository.findById(id)
                .map(ReceitaTools::formatar)
                .orElse("Nenhuma receita encontrada com id " + id);
    }

    static String formatar(Receita r) {
        return """
                Titulo: %s
                Categoria: %s
                Tempo: %s min | Porcoes: %s
                Ingredientes:
                %s
                Modo de preparo:
                %s
                """.formatted(r.getTitulo(), r.getCategoria(), r.getTempoPreparoMin(), r.getPorcoes(),
                r.getIngredientes(), r.getModoPreparo());
    }
}
