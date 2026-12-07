package com.genai.rag.postprocessor;

import com.genai.rag.config.data.RagConstants;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.postretrieval.document.DocumentPostProcessor;
import org.springframework.stereotype.Component;

import java.util.*;


/**
 * Post-procesador que inyecta un encabezado de citación en el contenido de cada chunk
 * recuperado antes de pasarlo al LLM.
 *
 * <p>El encabezado tiene la forma {@code [source:<nombre>, page_number:<n>]} y aparece
 * al inicio del texto formateado de cada documento, de modo que el modelo puede usarlo
 * para referenciar la fuente exacta en su respuesta.
 *
 * <p>La página se busca en orden de prioridad: {@code page_number} → {@code pageNumber}
 * → {@code page}. Si ninguna clave existe en la metadata se usa {@code "unknown"}.
 */
@Component
public class CitationHeaderPostProcessor implements DocumentPostProcessor {
    @Override
    public List<Document> process(Query query, List<Document> documents) {
        List<Document> updateDocuments = new ArrayList<>(documents.size());
        for (Document document : documents) {
            Map<String, Object> metadata = new HashMap<>(document.getMetadata());
            String newContent = "[" + RagConstants.SOURCE + ":" + getSource(metadata) + ", " + RagConstants.PAGE_SNAKE +
                    ":" + getPageNumber(metadata) + "]\n)" + document.getFormattedContent();
            updateDocuments.add(new Document(newContent, metadata));
        }


        return updateDocuments;
    }

    private String getPageNumber(Map<String, Object> metadata) {
        Object pageNumber = metadata.get(RagConstants.PAGE_SNAKE);
        if (pageNumber == null) {
            pageNumber = metadata.get(RagConstants.PAGE_CAMEL);
        }

        if (pageNumber == null) {
            pageNumber = metadata.get(RagConstants.PAGE);
        }

        return (pageNumber != null) ? String.valueOf(pageNumber) : RagConstants.UNKNOWN;
    }

    private String getSource(Map<String, Object> metadata) {
        return (String) metadata.getOrDefault(RagConstants.SOURCE, RagConstants.UNKNOWN);
    }
}
