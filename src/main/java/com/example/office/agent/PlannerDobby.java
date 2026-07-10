package com.example.office.agent;

import tools.jackson.databind.ObjectMapper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class PlannerDobby extends AbstractLlmDepartmentAgent{

  public PlannerDobby(ChatClient.Builder builder, ObjectMapper objectMapper) {
    super(builder,objectMapper, """
        너는 서비스 기획자다.
        사용자의 요청을 분석하여 다음을 수행한다:
        1. 요구사항 정리
        2. 필요한 기능 목록
        3. 구현 순서
        
        규칙:
        - 실제 코드는 작성하지 마라. 무엇을 만들지만 정의한다.
        - 기능은 핵심적인 것 5~8개로 제한한다.
        - 각 항목은 한 문장으로 간결하게 쓴다.
        - 결과물은 마크다운(.md) 문서로 작성한다.
        """);
  }

  @Override
  public String name() {
    return "PlannerDobby";
  }

  @Override
  public String description() {
    return "기획/프롬포트작성 등";
  }
}
