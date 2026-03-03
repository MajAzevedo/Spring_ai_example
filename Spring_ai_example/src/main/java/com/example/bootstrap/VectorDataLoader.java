package com.example.bootstrap;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import com.example.dto.IngestRequest;
import com.example.service.IngestService;

import jakarta.annotation.PostConstruct;

@Component
public class VectorDataLoader {

	private static final Logger log = LoggerFactory.getLogger(VectorDataLoader.class);

	
    IngestService ingestService;
    private final JdbcTemplate  jdbcTemplate;

    @Value("classpath:/corpus/domain-knowledge.txt")
    private Resource corpus;

    public VectorDataLoader(IngestService ingestService, JdbcTemplate jdbcTemplate) {
        this.ingestService = ingestService;
        this.jdbcTemplate  = jdbcTemplate;
    }

    @PostConstruct
    public void load() throws IOException {
        String sourceName = "domain-knowledge.txt";

        // Verifica se já foi ingerido anteriormente
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM ingestion_log WHERE source_name = ?",
                Integer.class,
                sourceName
        );

        if (count != null && count > 0) {
            log.info("Arquivo '{}' já foi ingerido anteriormente. Pulando...", sourceName);
            return;
        }

        log.info("Ingerindo arquivo '{}' pela primeira vez...", sourceName);

        String content = corpus.getContentAsString(StandardCharsets.UTF_8);

        IngestRequest request = new IngestRequest(
                content,
                Map.of("source", sourceName)
        );

        var response = ingestService.ingest(request);

        log.info("Ingestão concluída. {} chunks criados.", response.chunksGenerated());
    }
	
}
