package com.example.config;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.mariadb.MariaDBVectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class VectorStoreConfig {
	
	@Bean
	VectorStore vectorStore (JdbcTemplate jdbcTemplate, EmbeddingModel embeddingModel) {
		 // Ajuste os nomes de tabela/coluna conforme a implementação real do MariaDbVectorStore
        return MariaDBVectorStore.builder(jdbcTemplate, embeddingModel)
                //.tableName("ai_vectors")
                //.initializeSchema(true)
                .build();
	}

}
