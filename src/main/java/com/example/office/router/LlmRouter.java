package com.example.office.router;

import com.example.office.agent.DepartmentAgent;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * ★ 나중에 리팩토링으로 갈아끼울 자리 ★
 *
 * LLM(관리자 AI)이 각 부서의 설명(description)을 보고 "이 업무는 누가 맡아야 할지"를
 * 스스로 판단하게 만드는 라우터. 지금은 @Primary 가 없으므로 등록만 되어 있고
 * 실제로는 사용되지 않는다(= 토큰도 안 씀).
 *
 * 전환 방법:
 *   1) RuleBasedRouter 의 @Primary 를 떼고
 *   2) 이 클래스에 @Primary 를 붙이면
 * 관리자/부서 코드는 한 줄도 안 고치고 라우팅이 "AI 판단"으로 바뀐다.
 *
 * 아래 route() 는 전환 시 참고할 수 있는 예시 구현이다.
 */
@Component
public class LlmRouter implements Router {

    private final ChatClient chatClient;

    public LlmRouter(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem("""
                        너는 업무를 적절한 부서에 배정하는 '관리자'다.
                        주어진 부서 목록과 업무를 보고, 가장 알맞은 부서의 이름(name)만
                        다른 말 없이 정확히 한 단어로 답하라.
                        """)
                .build();
    }

    @Override
    public DepartmentAgent route(String task, List<DepartmentAgent> agents) {
        // 부서 목록을 "이름: 설명" 형태로 프롬프트에 넣어 LLM 에게 고르게 함
        String catalog = agents.stream()
                .map(a -> "- " + a.name() + ": " + a.description())
                .reduce("", (acc, line) -> acc + line + "\n");

        String prompt = "부서 목록:\n" + catalog + "\n업무: " + task + "\n\n담당 부서 이름:";

        String chosenName = chatClient.prompt()
                .user(prompt)
                .call()
                .content()
                .trim();

        return agents.stream()
                .filter(a -> chosenName.contains(a.name()))
                .findFirst()
                .orElse(agents.get(0)); // 못 고르면 첫 부서로 폴백
    }
}
