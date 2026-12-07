package com.genai.rag.config.data;


import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * Propiedades de configuración del pipeline RAG, mapeadas desde el prefijo {@code app.rag}
 * en {@code application.yaml}.
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "app.rag")
public class RagConfigData {
    /** Si es {@code true}, fuerza la reconstrucción del vector store al arrancar. */
    private boolean forceRebuild;
    /** Número máximo de chunks a recuperar del vector store por consulta. */
    private int topK;
    /** Umbral mínimo de similitud coseno para incluir un chunk en los resultados (0.0–1.0). */
    private double similarityThreshold;
    /** Número de chunks vecinos (hacia adelante y hacia atrás) que agrega {@code NeighbourStitchPostProcessor}. */
    private int radius;
    /** Configuración del splitter de texto en chunks. */
    private ChunkProperties chunk;
    /** Configuración del lector de PDFs. */
    private PdfProperties pdf;
    /** Mapa de sinónimos de dominio: término coloquial → término del documento. */
    private Map<String,String> synonyms;
    /** Configuración del expansor de queries (multi-query). */
    private QueryExpansionProperties QueryExpander;


    /** Parámetros del {@code TokenTextSplitter} que divide documentos en chunks. */
    @Data
    public static class ChunkProperties {
        /** Tamaño objetivo de cada chunk en tokens (encoding CL100K_BASE). */
        private int size;
        /** Mínimo de caracteres antes de intentar cortar en puntuación. */
        private int minChunkSize;
        /** Chunks con menos caracteres que este valor se descartan y no se embeben. */
        private int minChunkEmbed;
        /** Máximo de chunks por documento; el texto restante se descarta. */
        private int maxNumChunks;
        /** Si es {@code true}, conserva los saltos de línea dentro del chunk. */
        private boolean keepSeparator;
    }

    /** Parámetros del lector/transformador de archivos PDF. */
    @Data
    public static class PdfProperties {
        /** Modo de extracción de texto (p. ej. {@code "default"} o {@code "layout"}). */
        private String mode;
        /** Ruta del directorio o archivo PDF a indexar. */
        private String path;
        /** Número de páginas que se agrupan en un único {@code Document} al leer. */
        private int pagesPerDocument;
        /** Si es {@code true}, fuerza alineación a la izquierda en la extracción. */
        private boolean leftAlignment;
        /** Líneas a eliminar del inicio de cada página (cabeceras repetidas). */
        private int numberOfTopTextLinesToDelete;
        /** Líneas a eliminar del final de cada página (pies de página repetidos). */
        private int numberOfBottomTextLinesToDelete;
    }

    /** Parámetros del expansor de queries. */
    @Data
    public static class QueryExpansionProperties{
        /** Número de queries alternativas que el expansor genera para enriquecer la búsqueda. */
        private int numberOfQueries;
    }
}
