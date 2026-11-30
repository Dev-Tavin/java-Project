package br.com.chefia.ai;

import br.com.chefia.model.MensagemChat;
import br.com.chefia.model.Receita;
import br.com.chefia.repository.MensagemChatRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Todas as funcionalidades de GenAI do sistema, usando o ChatClient do Spring AI. */
@Service
public class ChefIaService {

    private static final Logger log = LoggerFactory.getLogger(ChefIaService.class);

    public static final List<String> CATEGORIAS = List.of(
            "Café da manhã", "Entrada", "Prato principal", "Acompanhamento",
            "Sobremesa", "Lanche", "Bebida", "Vegetariano", "Vegano");

    private static final String SISTEMA_CHEF = """
            Você é o "Chef IA", um chef de cozinha brasileiro, simpático e didático.
            Responda sempre em português do Brasil.
            Escreva em texto simples, sem Markdown (não use #, ** ou tabelas); para listas use hífens.
            Seja objetivo: respostas curtas e práticas, a não ser que o usuário peça detalhes.
            """;

    private final ChatClient chatClient;
    private final ReceitaTools receitaTools;
    private final MensagemChatRepository mensagemRepository;

    public ChefIaService(ChatClient.Builder builder, ReceitaTools receitaTools,
                         MensagemChatRepository mensagemRepository) {
        this.chatClient = builder.defaultSystem(SISTEMA_CHEF).build();
        this.receitaTools = receitaTools;
        this.mensagemRepository = mensagemRepository;
    }

    /** 1) Gera uma receita nova a partir dos ingredientes e restrições informados. */
    public ReceitaGerada gerarReceita(PedidoReceita pedido) {
        String prompt = """
                Crie UMA receita usando principalmente estes ingredientes que eu tenho em casa:
                %s

                Restrições/preferências: %s
                Categoria desejada: %s
                Tempo máximo de preparo: %s
                Número de porções: %s

                Regras:
                - Pode assumir que tenho itens básicos (sal, pimenta, óleo, água, açúcar).
                - Cada ingrediente deve trazer a quantidade (ex.: "2 xícaras de farinha de trigo").
                - Cada passo deve ser uma frase clara, sem numeração.
                - A categoria deve ser exatamente uma destas: %s
                - tempoPreparoMin e porcoes são números inteiros.
                """.formatted(
                pedido.getIngredientes(),
                vazioComo(pedido.getRestricoes(), "nenhuma"),
                vazioComo(pedido.getCategoria(), "qualquer uma"),
                pedido.getTempoMaximoMin() == null ? "sem limite" : pedido.getTempoMaximoMin() + " minutos",
                pedido.getPorcoes() == null ? 2 : pedido.getPorcoes(),
                String.join(", ", CATEGORIAS));

        return chamar("gerar receita", () -> chatClient.prompt()
                .user(prompt)
                .call()
                .entity(ReceitaGerada.class));
    }

    /** 2) Sugere dicas, substituições, variações e harmonização para uma receita. */
    public String sugerirDicas(Receita receita) {
        String prompt = """
                Analise a receita abaixo e responda com quatro seções curtas, cada uma com um título em
                MAIÚSCULAS seguido de 2 a 4 itens com hífen:
                DICAS DO CHEF, SUBSTITUIÇÕES, VARIAÇÕES, HARMONIZAÇÃO.

                %s
                """.formatted(ReceitaTools.formatar(receita));

        return chamar("sugerir dicas", () -> chatClient.prompt().user(prompt).call().content());
    }

    /** 3) Estima a informação nutricional por porção. */
    public InfoNutricional estimarNutricao(Receita receita) {
        String prompt = """
                Estime a informação nutricional POR PORÇÃO da receita abaixo.
                Os valores são estimativas: em "observacoes" explique brevemente a base do cálculo
                e destaque pontos de atenção (ex.: muito sódio, alergênicos), em até 3 frases.

                %s
                """.formatted(ReceitaTools.formatar(receita));

        return chamar("estimar nutrição", () -> chatClient.prompt()
                .user(prompt)
                .call()
                .entity(InfoNutricional.class));
    }

    /**
     * 4) Chat com o Chef IA. O histórico fica no banco e o modelo pode chamar
     * ferramentas (tool calling) para consultar as receitas salvas.
     */
    @Transactional
    public String conversar(String pergunta) {
        List<MensagemChat> anteriores = new ArrayList<>(mensagemRepository.findTop20ByOrderByIdDesc());
        java.util.Collections.reverse(anteriores);

        List<Message> historico = new ArrayList<>();
        for (MensagemChat m : anteriores) {
            historico.add(m.isDoUsuario()
                    ? new UserMessage(m.getConteudo())
                    : new AssistantMessage(m.getConteudo()));
        }
        // a API exige que a conversa comece com uma mensagem do usuário
        while (!historico.isEmpty() && !(historico.getFirst() instanceof UserMessage)) {
            historico.removeFirst();
        }

        String resposta = chamar("chat", () -> chatClient.prompt()
                .system(s -> s.text(SISTEMA_CHEF + """

                        Você tem acesso ao livro de receitas do usuário através de ferramentas.
                        Quando a pergunta envolver "minhas receitas", o que cozinhar com o que já tenho salvo,
                        ou uma receita específica, use as ferramentas para consultar antes de responder.
                        """))
                .messages(historico)
                .user(pergunta)
                .tools(receitaTools)
                .call()
                .content());

        mensagemRepository.save(new MensagemChat(MensagemChat.Papel.USUARIO, pergunta));
        mensagemRepository.save(new MensagemChat(MensagemChat.Papel.ASSISTENTE, resposta));
        return resposta;
    }

    @Transactional
    public void limparConversa() {
        mensagemRepository.deleteAll();
    }

    private <T> T chamar(String operacao, Supplier<T> chamada) {
        T resultado;
        try {
            resultado = chamada.get();
        } catch (Exception e) {
            log.error("Falha ao {} com a IA", operacao, e);
            throw new IaIndisponivelException(
                    "Não foi possível falar com a IA agora (" + operacao + "). "
                            + "Verifique se a chave GEMINI_API_KEY está configurada. Detalhe: " + e.getMessage(), e);
        }
        if (resultado == null || (resultado instanceof String s && s.isBlank())) {
            throw new IaIndisponivelException(
                    "A IA não retornou conteúdo para: " + operacao + ". Tente reformular o pedido.", null);
        }
        return resultado;
    }

    private static String vazioComo(String valor, String padrao) {
        return valor == null || valor.isBlank() ? padrao : valor;
    }
}
