package com.example.office.agent;

import tools.jackson.databind.ObjectMapper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

/**
 * 개발 부서 B - 프론트엔드/UI 담당.
 * <p>
 * DevAgentA 와 똑같은 구조. 다른 건 "역할 프롬프트"와 "담당 설명"뿐. → 부서를 늘린다는 게 이런 클래스를 하나 더 만드는 것임을 보여주는 예.
 */
@Component
public class FrontEndDobby extends AbstractLlmDepartmentAgent {

  public FrontEndDobby(ChatClient.Builder builder, ObjectMapper objectMapper) {
    super(builder, objectMapper, """
        너는 프론트엔드 개발자다.
        HTML, CSS, JavaScript 를 사용하여 화면을 개발한다.
        화면, UI/UX, 사용자 인터랙션 관련 업무를 담당한다.
        결과물은 HTML 파일 하나에 CSS 와 JavaScript 를 포함하여 작성한다.
        파일 확장자는 .html 로 한다.
        한국어로 주석을 작성한다.
        """);
  }

  @Override
  public String name() {
    return "FrontEndDobby";
  }

  @Override
  public String description() {
    return "프론트엔드/UI/화면/컴포넌트 관련 개발";
  }
}
