package com.genai.rag.preprocessor;

import com.genai.rag.config.data.RagConfigData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.preretrieval.query.transformation.QueryTransformer;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Transformador de query previo a la recuperación (pre-retrieval) del pipeline RAG.
 *
 * <p>Normaliza la pregunta del usuario antes de calcular su embedding y buscar en el
 * vector store, para que los términos coloquiales coincidan con el vocabulario de
 * dominio de los documentos indexados. No modifica los chunks ni el prompt final:
 * {@code RetrievalAugmentationAdvisor} usa la query transformada solo para la búsqueda
 * y arma el prompt con la query original.
 *
 * <p>Pasos (deterministas, sin llamadas a LLM):
 * <ol>
 *   <li>Limpieza: quita espacios en los extremos, prefijos de cortesía
 *       ("please", "can you", "could you") y el '?' final cuando va precedido de espacios.</li>
 *   <li>Sinónimos: reemplaza cada término configurado en {@code RagConfigData#getSynonyms()}
 *       por su equivalente de dominio. La coincidencia es por palabra completa ({@code \b})
 *       y no distingue mayúsculas. Las reglas se aplican en secuencia, por lo que una regla
 *       puede actuar sobre el resultado de otra anterior.</li>
 * </ol>
 *
 * <p>La {@link Query} resultante se construye solo con el texto: no conserva
 * {@code history} ni {@code context} de la query de entrada.
 */
@Slf4j
@Component
public class DomainSynonymTransformer implements QueryTransformer {
    private final Map<Pattern, String> replacements;

    public DomainSynonymTransformer(RagConfigData ragConfigData) {
        Map<String, String> synonymMap = ragConfigData.getSynonyms();
        this.replacements = new LinkedHashMap<>();
        if (synonymMap != null) {
            synonymMap.forEach((k, v) ->
                    this.replacements.put(Pattern.compile("\\b" + Pattern.quote(k) + "\\b",
                            Pattern.CASE_INSENSITIVE), v));
        }
    }

    @Override
    public Query transform(Query query) {
        String queryText = query.text();
        if (queryText.isBlank()) {
            return query;
        }

        String cleanedText = getCleanedText(queryText);

        cleanedText = applyDomainSynonyms(cleanedText);

        log.info("Transformed query: {}", cleanedText);

        return Query.builder().text(cleanedText).build();
    }

    private String getCleanedText(String queryText) {
        return queryText.trim()
                .replaceAll("(?i)^(please|can you|could you)\\s+", "") // polite prefixed
                .replaceAll("\\s+\\?$", ""); // trailing question mark
    }

    private String applyDomainSynonyms(String cleanedText) {
        for (var entry : replacements.entrySet()) {
            cleanedText = entry.getKey().matcher(cleanedText).replaceAll(entry.getValue());
        }
        return cleanedText;
    }

}