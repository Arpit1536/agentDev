package com.arpit.agentdev.service;

import com.arpit.agentdev.dto.request.SemanticSearchRequest;
import com.arpit.agentdev.dto.response.RetrievedContextResponse;
import com.arpit.agentdev.dto.response.SemanticSearchResponse;
import com.arpit.agentdev.model.entity.ProjectContext;
import com.arpit.agentdev.model.entity.ProjectMemory;
import com.arpit.agentdev.repository.ProjectContextRepository;
import com.arpit.agentdev.repository.ProjectMemoryRepository;
import com.arpit.agentdev.repository.ProjectRepository;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class SemanticContextService {

    private final VectorStore vectorStore;
    private final ProjectRepository projectRepository;
    private final ProjectContextRepository contextRepository;
    private final ProjectMemoryRepository memoryRepository;

    public SemanticContextService(
            VectorStore vectorStore,
            ProjectRepository projectRepository,
            ProjectContextRepository contextRepository,
            ProjectMemoryRepository memoryRepository
    ) {
        this.vectorStore = vectorStore;
        this.projectRepository = projectRepository;
        this.contextRepository = contextRepository;
        this.memoryRepository = memoryRepository;
    }

    // ==========================================
    // INDEX PROJECT CONTEXT AND MEMORIES
    // ==========================================

    public int indexProject(UUID projectId) {

        if (!projectRepository.existsById(projectId)) {
            throw new IllegalArgumentException("Project not found");
        }

        List<Document> documents = new ArrayList<>();

        // Retrieve active project contexts
        List<ProjectContext> contexts =
                contextRepository.findByProjectIdAndActiveTrue(projectId);

        for (ProjectContext context : contexts) {

            String content = context.getTitle() + "\n"
                    + context.getContent();

            Map<String, Object> metadata = new HashMap<>();

            metadata.put("projectId", projectId.toString());
            metadata.put("recordType", "PROJECT_CONTEXT");
            metadata.put("sourceId", context.getId().toString());
            metadata.put("contextType", context.getContextType().toString());
            metadata.put("importance", context.getImportance());

            Document document = new Document(
                    "context-" + context.getId(),
                    content,
                    metadata
            );

            documents.add(document);
        }

        // Retrieve project memories
        List<ProjectMemory> memories =
                memoryRepository.findByProjectId(projectId);

        for (ProjectMemory memory : memories) {

            Map<String, Object> metadata = new HashMap<>();

            metadata.put("projectId", projectId.toString());
            metadata.put("recordType", "PROJECT_MEMORY");
            metadata.put("sourceId", memory.getId().toString());
            metadata.put("memoryType", memory.getMemoryType().toString());
            metadata.put("version", memory.getVersion());

            Document document = new Document(
                    "memory-" + memory.getId(),
                    memory.getContent(),
                    metadata
            );

            documents.add(document);
        }

        if (documents.isEmpty()) {
            return 0;
        }

        // Spring AI generates embeddings and stores documents
        vectorStore.add(documents);

        return documents.size();
    }


    // ==========================================
    // SEMANTIC SEARCH
    // ==========================================

    public SemanticSearchResponse searchProjectContext(
            UUID projectId,
            SemanticSearchRequest request
    ) {

        if (!projectRepository.existsById(projectId)) {
            throw new IllegalArgumentException("Project not found");
        }

        int topK = request.topK() == null ? 5 : request.topK();

        String filter = "projectId == '" + projectId + "'";

        SearchRequest searchRequest = SearchRequest.builder()
                .query(request.query())
                .topK(topK)
                .similarityThreshold(0.60)
                .filterExpression(filter)
                .build();

        List<Document> documents =
                vectorStore.similaritySearch(searchRequest);

        List<RetrievedContextResponse> results = documents.stream()
                .map(document -> new RetrievedContextResponse(
                        document.getId(),
                        document.getText(),
                        document.getMetadata()
                ))
                .toList();

        return new SemanticSearchResponse(
                projectId,
                request.query(),
                results.size(),
                results
        );
    }
}