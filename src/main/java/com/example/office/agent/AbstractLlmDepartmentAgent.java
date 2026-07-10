package com.example.office.agent;

import java.util.List;
import tools.jackson.databind.ObjectMapper;
import org.springframework.ai.chat.client.ChatClient;


public abstract class AbstractLlmDepartmentAgent implements DepartmentAgent {

    // 모든 부서가 공통으로 지킬 "출력 형식 규칙". 여기 한 곳에만 둔다.
    private static final String OUTPUT_FORMAT_RULE = """
        
        [답변 형식 규칙]
        너는 반드시 아래 JSON 배열 형식으로만 답한다.
        인사말, 설명, 마크다운 코드블록(```) 을 절대 붙이지 마라.
        필요한 파일들을 각각 하나의 객체로 만들어 배열에 담아라.
        
        
        형식:
        [
          {"filePath": "폴더 경로", "fileName": "파일이름1.확장자", "fileContent": "파일1의 전체 내용"},
          {"filePath": "폴더 경로", "fileName": "파일이름2.확장자", "fileContent": "파일2의 전체 내용"}
        ]
        
        [파일 경로 규칙]
        - filePath 는 프로젝트 루트 기준의 폴더 경로다 (파일명은 제외).
        - Java 파일은 역할에 따라 아래 폴더에 배치한다:
          - Controller → src/main/java/com/example/controller
          - Service → src/main/java/com/example/service
          - Repository → src/main/java/com/example/repository
          - Entity/모델 → src/main/java/com/example/entity
        - HTML/화면 파일 → src/main/resources/templates
        - 그 외 문서(.md 등) → docs
        - 각 Java 파일 맨 위에는 폴더에 맞는 package 선언을 반드시 포함한다.
        
        [import 규칙 중요.]
        - Java 코드에서는 javax 대신 반드시 jakarta 패키지를 사용한다.
          (예: javax.persistence → jakarta.persistence, javax.servlet → jakarta.servlet)
        
        각 fileContent 는 파일의 실제 내용을 담되, 유효한 JSON 문자열이 되도록 작성한다.
        한글 등 유니코드 문자는 \\uXXXX 로 변환하지 말고 원래 문자 그대로 쓴다.
        (예: "이미" 를 "\\uc774\\ubbf8" 로 쓰지 마라)
        파일이 하나뿐이어도 반드시 배열 형태로 답한다.
        """;

    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;

    protected AbstractLlmDepartmentAgent(ChatClient.Builder builder,
       ObjectMapper objectMapper,
        String systemPrompt) {
        this.chatClient = builder
            // 부서별 역할 + 공통 출력 규칙을 이어붙인다
            .defaultSystem(systemPrompt + OUTPUT_FORMAT_RULE)
            .build();
        this.objectMapper = objectMapper;
    }

    @Override
    public List<CodeArtifact> handle(String task) {
        String json = chatClient.prompt()
            .user(task)
            .call()
            .content();

        try {
            return objectMapper.readValue(json,
                objectMapper.getTypeFactory()
                    .constructCollectionType(List.class, CodeArtifact.class));
        } catch (Exception e) {
            throw new RuntimeException("LLM 응답을 List<CodeArtifact> 로 변환 실패: " + json, e);
        }
    }
}