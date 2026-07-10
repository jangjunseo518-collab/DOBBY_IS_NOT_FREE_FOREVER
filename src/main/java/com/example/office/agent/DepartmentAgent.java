package com.example.office.agent;

import java.util.List;

/**
 * 모든 "부서 에이전트"의 공통 규격.
 *
 * 부서를 늘리고 싶으면 이 인터페이스를 구현한 클래스에 @Component 만 붙이면 됨.
 * 그러면 관리자(ManagerService)가 자동으로 인식함 → 관리자 코드는 안 건드려도 됨.
 * 이게 "확장 가능성을 열어둔다"의 실제 구현.
 */
public interface DepartmentAgent {

    /** 부서 식별자 (예: "BackEndDobby"). 라우팅 결과 표시/선택에 사용 */
    String name();

    /** 이 부서가 뭘 담당하는지 한 줄 설명. 나중에 LLM 라우터가 판단 근거로 씀 */
    String description();

    /** 실제 업무 처리. 여기서 LLM 이 호출됨 */
    List<CodeArtifact> handle(String task);
}
