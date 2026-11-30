package br.com.chefia.config;

import br.com.chefia.model.Receita;
import br.com.chefia.repository.ReceitaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Popula o banco com algumas receitas de exemplo na primeira execucao. */
@Component
public class DadosIniciais implements CommandLineRunner {

    private final ReceitaRepository repository;

    public DadosIniciais(ReceitaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) return;

        repository.save(receita("Bolo de cenoura com cobertura de chocolate", "Sobremesa",
                "Clássico da tarde brasileira, fofinho e com calda de chocolate.",
                """
                3 cenouras médias picadas
                3 ovos
                1 xícara de óleo
                2 xícaras de açúcar
                2 xícaras de farinha de trigo
                1 colher de sopa de fermento em pó
                4 colheres de sopa de chocolate em pó (calda)
                1 colher de sopa de manteiga (calda)
                """,
                """
                Bata no liquidificador as cenouras, os ovos e o óleo até ficar homogêneo.
                Em uma tigela, misture o creme com o açúcar e a farinha.
                Adicione o fermento e misture delicadamente.
                Asse em forma untada a 180 °C por cerca de 40 minutos.
                Para a calda, leve ao fogo o chocolate, a manteiga e 3 colheres de açúcar com um pouco de leite até engrossar.
                """, 60, 12, true));

        repository.save(receita("Frango grelhado com limão e ervas", "Prato principal",
                "Peito de frango suculento, rápido e leve.",
                """
                2 filés de peito de frango
                Suco de 1 limão
                2 dentes de alho amassados
                1 colher de chá de orégano
                Sal e pimenta a gosto
                1 colher de sopa de azeite
                """,
                """
                Tempere o frango com limão, alho, orégano, sal e pimenta e deixe marinar por 15 minutos.
                Aqueça uma frigideira com o azeite em fogo médio-alto.
                Grelhe os filés por 5 a 6 minutos de cada lado até dourar e cozinhar por completo.
                Descanse 2 minutos antes de fatiar.
                """, 30, 2, false));

        repository.save(receita("Salada de grão-de-bico", "Vegano",
                "Salada fresca e proteica, ótima para marmita.",
                """
                2 xícaras de grão-de-bico cozido
                1 tomate picado
                1/2 cebola roxa picada
                1/2 pepino em cubos
                Salsinha picada a gosto
                Suco de 1 limão
                2 colheres de sopa de azeite
                Sal a gosto
                """,
                """
                Misture o grão-de-bico, o tomate, a cebola e o pepino em uma tigela.
                Tempere com limão, azeite e sal.
                Finalize com salsinha e sirva gelada.
                """, 15, 3, false));
    }

    private static Receita receita(String titulo, String categoria, String descricao, String ingredientes,
                                   String preparo, int tempo, int porcoes, boolean favorita) {
        Receita r = new Receita();
        r.setTitulo(titulo);
        r.setCategoria(categoria);
        r.setDescricao(descricao);
        r.setIngredientes(ingredientes.strip());
        r.setModoPreparo(preparo.strip());
        r.setTempoPreparoMin(tempo);
        r.setPorcoes(porcoes);
        r.setFavorita(favorita);
        return r;
    }
}
