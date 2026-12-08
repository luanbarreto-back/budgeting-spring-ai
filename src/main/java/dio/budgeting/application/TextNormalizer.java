package dio.budgeting.application;

import java.text.Normalizer;
import java.util.Locale;

/** Compara categorias sem se importar com acento ou caixa ("Alimentação" == "alimentacao"). */
final class TextNormalizer {

    private TextNormalizer() {
    }

    static String normalize(String text) {
        if (text == null) {
            return "";
        }
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .trim();
    }
}
