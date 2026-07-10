package com.example.office.router;

import com.example.office.agent.DepartmentAgent;

import java.util.List;

/**
 * "이 업무를 어느 부서가 맡을지" 결정하는 부분.
 *
 * 이걸 인터페이스로 따로 뺀 게 이 프로젝트의 핵심 설계다.
 *  - 지금:  RuleBasedRouter (고정 규칙, LLM 안 씀, 토큰 0)
 *  - 나중: LlmRouter       (LLM 이 판단)
 *
 * 나중에 LLM 라우팅으로 리팩토링할 때, 관리자(ManagerService)는 이 인터페이스만
 * 알고 있으므로 관리자/부서 코드는 손대지 않고 구현체만 갈아끼우면 된다.
 */
public interface Router {

    /**
     * @param task   처리할 업무
     * @param agents 현재 등록된 모든 부서 (스프링이 자동 주입해줌)
     * @return 이 업무를 맡을 부서
     */
    DepartmentAgent route(String task, List<DepartmentAgent> agents);
}
