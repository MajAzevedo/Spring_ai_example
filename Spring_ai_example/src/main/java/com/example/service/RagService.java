package com.example.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

@Service
public class RagService {
	
	private final ChatClient chatClient;
	private final VectorStore vectorStore;
	
	public RagService(ChatClient.Builder chatClientbuilder, VectorStore vectorStore) {
		this.chatClient = chatClientbuilder.defaultSystem("""
                Você é um assistente especializado.
                Responda apenas com base no contexto fornecido.
                Se não souber a resposta, diga claramente que não sabe.
                Responda sempre em português.
                """)
				.build();
		this.vectorStore = vectorStore;
	}
	
public String answer(@RequestParam String question) {
		
		
		SearchRequest request = SearchRequest.builder()
				.query(question)
				.topK(5)
				.similarityThreshold(0.7)
				.build();
		QuestionAnswerAdvisor advisor = QuestionAnswerAdvisor.builder(vectorStore).searchRequest(request).build();
		return chatClient
				.prompt()
				.advisors(advisor)
				.user(question)
				.call()
				.content();
	}

}
