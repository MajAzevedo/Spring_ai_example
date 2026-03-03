package com.example.dto;

import java.util.Map;

public record IngestRequest (/**
	     * Texto livre a ser ingerido como documento.
	     * Pode ser um parágrafo, um artigo inteiro, etc.
	     */
	    String content,

	    /**
	     * Metadados opcionais: source, author, category, etc.
	     * Exemplo: { "source": "manual-api", "category": "suporte" }
	     */
	    Map<String, Object> metadata
	    ){
    

public IngestRequest {
    if (content == null || content.isBlank()) {
        throw new IllegalArgumentException("O campo 'content' não pode ser vazio.");
    }
    if (metadata == null) {
        metadata = Map.of();
    }
}

}
