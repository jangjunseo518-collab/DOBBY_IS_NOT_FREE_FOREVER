package com.example.office.router;

import com.example.office.agent.DepartmentAgent;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 지금 활성화된 라우터. 키워드 기반의 고정 규칙으로 부서를 고른다.
 * LLM 을 전혀 호출하지 않으므로 토큰 소모 0.
 *
 * @Primary : Router 구현체가 여러 개(RuleBasedRouter, LlmRouter)일 때
 *            "기본으로 이걸 주입하라"는 표시.
 *            나중에 LLM 라우팅으로 바꾸려면 이 @Primary 를 LlmRouter 로 옮기면 끝.
 */
@Component
@Primary
public class RuleBasedRouter implements Router {

    @Override
    public DepartmentAgent route(String task, List<DepartmentAgent> agents) {
        String t = task.toLowerCase();

        String target;
        if (t.contains("기획") || t.contains("요구사항") || t.contains("명세") || t.contains("정리") ) {
            target = "PlannerDobby";
        } else if (t.contains("ui") || t.contains("화면") || t.contains("프론트")
            || t.contains("컴포넌트") || t.contains("버튼") || t.contains("디자인")) {
            target = "FrontEndDobby";
        } else {
            target = "BackEndDobby";
        }

        return agents.stream()
            .filter(a -> a.name().equals(target))
            .findFirst()
            .orElse(agents.get(0));
    }
}
