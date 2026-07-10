package com.example.office.manager;

import com.example.office.agent.CodeArtifact;
import com.example.office.agent.DepartmentAgent;
import com.example.office.router.Router;
import com.example.office.storage.ArtifactWriter;
import com.example.office.storage.ProjectScaffolder;
import java.util.ArrayList;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 관리자. 업무를 받아 라우터에게 "누가 맡지?"를 묻고, 정해진 부서에 위임한다.
 * <p>
 * 두 가지 주입에 주목: - Router router          → @Primary 가 붙은 구현체(지금은 RuleBasedRouter)가 들어옴. 나중에
 * LlmRouter 로 바꿔도 이 클래스는 그대로. - List<DepartmentAgent>  → DepartmentAgent 를 구현한 모든 빈이 자동으로 리스트에 담김.
 * 부서를 늘려도 이 클래스는 그대로. ← 확장 포인트
 */
@Service
public class ManagerService {

  private final Router router;
  private final List<DepartmentAgent> agents;
  private final ArtifactWriter artifactWriter;
  private final ProjectScaffolder projectScaffolder;

  public ManagerService(Router router, List<DepartmentAgent> agents,
      ArtifactWriter artifactWriter, ProjectScaffolder projectScaffolder) {
    this.router = router;
    this.agents = agents;
    this.artifactWriter = artifactWriter;
    this.projectScaffolder = projectScaffolder;
  }

  public List<ManagerResult> assign(String task, List<String> pipeline, String projectName) {

    if(projectName == null|| projectName.isEmpty()){
      projectName = "generated-project";
    }

    projectScaffolder.scaffold(projectName);   // ← 뼈대부터 한 번 깔기 (반복문 전)

    List<ManagerResult> results = new ArrayList<>();   // 각 부서 결과를 모을 리스트
    String previousOutput = "";                        // 이전 부서의 결과물 (처음엔 없음)

    // pipeline 에 적힌 부서 이름 순서대로 실행
    for (String deptName : pipeline) {
      // 1. 그 이름의 부서를 찾는다
      DepartmentAgent agent = agents.stream()
          .filter(a -> a.name().equals(deptName))
          .findFirst()
          .orElseThrow(() -> new RuntimeException("그런 부서 없음: " + deptName));

      // 2. 입력을 만든다: 원래 task + 이전 부서 결과(있으면)
      String input = task;
      if (!previousOutput.isEmpty()) {
        input = task + "\n\n[참고할 이전 작업 결과]\n" + previousOutput;
      }

      // 3. 부서 실행
      List<CodeArtifact> artifacts = agent.handle(input);

      // 4. 저장
      for (CodeArtifact artifact : artifacts) {
        artifactWriter.write(artifact, projectName);
      }

      // 5. 결과 기록 + 다음 부서를 위해 이 결과를 "이전 결과"로 저장
      results.add(new ManagerResult(agent.name(), artifacts));

      // 6. 다음 부서를 위해 이전 결과를 문자열로 합침
      StringBuilder sb = new StringBuilder();
      for (CodeArtifact artifact : artifacts) {
        sb.append("파일: ").append(artifact.fileName()).append("\n");
        sb.append(artifact.fileContent()).append("\n\n");
      }
      previousOutput = sb.toString();

    }   // ← pipeline for 반복문 닫기 (이게 빠졌었음)

    return results;   // ← 반복문 끝난 뒤 리턴
  }   // ← assign 메서드 닫기

  /**
   * 현재 등록된 부서 이름 목록 (확인용)
   */
  public List<String> departmentNames() {
    return agents.stream().map(DepartmentAgent::name).toList();
  }

  public record ManagerResult(String department, List<CodeArtifact> results) {

  }
}