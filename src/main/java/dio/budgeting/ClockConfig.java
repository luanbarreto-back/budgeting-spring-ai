package dio.budgeting;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Expõe um {@link Clock} para que "hoje" nunca seja lido direto do sistema.
 * Isso deixa os use cases testáveis (nos testes usamos um Clock fixo).
 */
@Configuration
public class ClockConfig {

    @Bean
    Clock clock(@Value("${app.timezone:America/Sao_Paulo}") String timezone) {
        return Clock.system(ZoneId.of(timezone));
    }
}
