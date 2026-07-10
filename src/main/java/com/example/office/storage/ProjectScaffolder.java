package com.example.office.storage;

import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

@Component
public class ProjectScaffolder {

  @Value("${office.output-dir}")
  private String outputDir;

  /**
   * 프로젝트 뼈대를 깐다. 이미 있으면(build.gradle 존재) 스킵 → 이어작업 지원.
   * @return 새로 깔았으면 true, 이미 있어서 스킵했으면 false
   */
  public boolean scaffold(String projectName) {
    try {
      // 이 프로젝트의 루트 폴더: file_repository/{projectName}
      Path projectRoot = Path.of(outputDir, projectName);

      // 이미 build.gradle 이 있으면 = 기존 프로젝트 → 뼈대 스킵
      if (Files.exists(projectRoot.resolve("build.gradle"))) {
        System.out.println("기존 프로젝트 발견, 뼈대 생성 스킵: " + projectName);
        return false;
      }

      // 뼈대 파일들을 template 에서 읽어 치환 후 복사
      copyTemplate("templates/build.gradle.template",
          projectRoot.resolve("build.gradle"), projectName);
      copyTemplate("templates/settings.gradle.template",
          projectRoot.resolve("settings.gradle"), projectName);
      copyTemplate("templates/application.yml.template",
          projectRoot.resolve("src/main/resources/application.yml"), projectName);
      copyTemplate("templates/Application.java.template",
          projectRoot.resolve("src/main/java/com/example/Application.java"), projectName);

      System.out.println("새 프로젝트 뼈대 생성 완료: " + projectName);
      return true;
    } catch (Exception e) {
      throw new RuntimeException("뼈대 생성 실패: " + projectName, e);
    }
  }

  // template 를 읽어 {{projectName}} 치환 후 target 에 저장
  private void copyTemplate(String templatePath, Path target, String projectName) throws Exception {
    ClassPathResource resource = new ClassPathResource(templatePath);
    String content = new String(resource.getInputStream().readAllBytes());

    // {{projectName}} 을 실제 이름으로 바꿔치기
    content = content.replace("{{projectName}}", projectName);

    Files.createDirectories(target.getParent());
    Files.writeString(target, content);
  }
}