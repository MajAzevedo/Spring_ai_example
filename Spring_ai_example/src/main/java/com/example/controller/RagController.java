package com.example.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.service.RagService;

@RestController
@RequestMapping("/api/rag")
public class RagController {

	private final RagService ragService;
	
	
	
	public RagController(RagService ragService) {
        this.ragService = ragService;
    
	}
	
	/**
     * GET /api/rag/answer?question=Qual+é+o+prazo+de+entrega?
     */
    @GetMapping("/answer")
    public ResponseEntity<String> answer(@RequestParam String question) {
        String response = ragService.answer(question);
        return ResponseEntity.ok(response);
    }
}
