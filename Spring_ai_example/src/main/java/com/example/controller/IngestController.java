package com.example.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.dto.IngestRequest;
import com.example.dto.IngestResponse;
import com.example.service.IngestService;

@RestController
@RequestMapping("/api/ingest")
public class IngestController {
	
	private final IngestService ingestService;

    public IngestController(IngestService ingestService) {
        this.ingestService = ingestService;
    }

    // ----------------------------------------------------------
    // POST /api/ingest
    // Ingere um único documento
    // ----------------------------------------------------------
    @PostMapping
    public ResponseEntity<IngestResponse> ingest(
            @RequestBody IngestRequest request) {

        IngestResponse response = ingestService.ingest(request);
        return ResponseEntity.ok(response);
    }

    // ----------------------------------------------------------
    // POST /api/ingest/batch
    // Ingere múltiplos documentos de uma vez
    // ----------------------------------------------------------
    @PostMapping("/batch")
    public ResponseEntity<List<IngestResponse>> ingestBatch(
            @RequestBody List<IngestRequest> requests) {

        List<IngestResponse> responses = ingestService.ingestBatch(requests);
        return ResponseEntity.ok(responses);
    }

    // ----------------------------------------------------------
    // DELETE /api/ingest/{id}
    // Remove um chunk específico pelo ID
    // ----------------------------------------------------------
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        ingestService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
