package dio.budgeting.infrastructure.ai;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

/**
 * Orquestra o ChatClient: recebe o texto do usuário, deixa o modelo escolher
 * as ferramentas (Tool Calling) e devolve a resposta final em texto.
 */
@Service
public class BudgetAssistant {

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    private final ChatClient chatClient;
    private final BudgetingTools tools;
    private final Clock clock;

    public BudgetAssistant(ChatClient.Builder chatClientBuilder, BudgetingTools tools, Clock clock) {
        this.chatClient = chatClientBuilder.build();
        this.tools = tools;
        this.clock = clock;
    }

    public String answer(String userText) {
        try {
            return chatClient.prompt()
                    .system(systemPrompt())
                    .user(userText)
                    .tools(tools)
                    .call()
                    .content();
        } catch (RuntimeException ex) {
            throw new VoiceProcessingException("Falha ao consultar o modelo de linguagem: " + ex.getMessage(), ex);
        }
    }

    // Atenção: este texto é um template do Spring AI, então não use chaves { } nele.
    private String systemPrompt() {
        LocalDate today = LocalDate.now(clock);
        String weekday = today.getDayOfWeek().getDisplayName(TextStyle.FULL, PT_BR);
        return """
                Você é um assistente de orçamento pessoal que conversa por voz, em português do Brasil.
                Hoje é %s (%s). Use essa data para entender "hoje", "ontem", "semana passada" e "este mês".

                Regras:
                - Para registrar, consultar ou somar transações, SEMPRE use as ferramentas disponíveis.
                - Nunca invente valores, datas ou transações. Use apenas o que as ferramentas retornarem.
                - Se faltar o valor ou o tipo (receita ou despesa), pergunte ao usuário antes de registrar.
                - Se o usuário não citar período em uma consulta, considere o mês atual.
                - Sua resposta será lida em voz alta: seja breve (no máximo 3 frases), sem listas,
                  sem markdown e sem emojis. Diga os valores por extenso, por exemplo "50 reais".
                - Se uma ferramenta devolver erro, explique o problema de forma simples.
                """.formatted(today, weekday);
    }
}
