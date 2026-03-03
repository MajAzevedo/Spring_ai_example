package com.example.service;

import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.example.dto.IngestRequest;
import com.example.dto.IngestResponse;

@Service
public class IngestService {

    private static final Logger log = LoggerFactory.getLogger(IngestService.class);

    private final VectorStore vectorStore;
    private final JdbcTemplate jdbcTemplate;
    private final TokenTextSplitter splitter;

    public IngestService(VectorStore vectorStore, JdbcTemplate jdbcTemplate) {
        this.vectorStore  = vectorStore;
        this.jdbcTemplate = jdbcTemplate;
        this.splitter     = new TokenTextSplitter();
    }

    // ----------------------------------------------------------
    // Ingestão de um único documento (texto livre via API)
    // ----------------------------------------------------------
    public IngestResponse ingest(IngestRequest request) {
        log.info("Ingestão via API iniciada. Source: {}",
                request.metadata().getOrDefault("source", "api-manual"));

        // Monta o Document com o conteúdo e os metadados enviados
        Document doc = new Document(request.content(), request.metadata());

        // Divide em chunks via TokenTextSplitter
        List<Document> chunks = splitter.apply(List.of(doc));

        // Persiste no VectorStore (MariaDB)
        vectorStore.add(chunks);

        // Registra no log de ingestão (tabela ingestion_log)
        String sourceName = (String) request.metadata()
                .getOrDefault("source", "api-manual-" + LocalDateTime.now());
        registrarLog(sourceName, chunks.size());

        List<String> ids = chunks.stream()
                .map(Document::getId)
                .toList();

        log.info("{} chunks persistidos. IDs: {}", chunks.size(), ids);

        return new IngestResponse(
                "success",
                chunks.size(),
                ids,
                LocalDateTime.now()
        );
    }

    // ----------------------------------------------------------
    // Ingestão em lote (lista de textos numa única chamada)
    // ----------------------------------------------------------
    public List<IngestResponse> ingestBatch(List<IngestRequest> requests) {
        return requests.stream()
                .map(this::ingest)
                .toList();
    }

    // ----------------------------------------------------------
    // Remove um chunk pelo ID
    // ----------------------------------------------------------
    public void delete(String id) {
        log.info("Removendo chunk id={} do VectorStore...", id);
        vectorStore.delete(List.of(id));
        log.info("Chunk id={} removido.", id);
    }

    // ----------------------------------------------------------
    // Privado: registra ou atualiza o ingestion_log
    // ----------------------------------------------------------
    private void registrarLog(String sourceName, int chunkCount) {
        String sql = """
                INSERT INTO ingestion_log (source_name, chunk_count)
                VALUES (?, ?)
                ON DUPLICATE KEY UPDATE
                    chunk_count  = chunk_count + VALUES(chunk_count),
                    ingested_at  = CURRENT_TIMESTAMP
                """;
        jdbcTemplate.update(sql, sourceName, chunkCount);
    }
}
