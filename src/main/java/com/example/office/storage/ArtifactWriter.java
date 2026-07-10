package com.example.office.storage;

import com.example.office.agent.CodeArtifact;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ArtifactWriter {

  @Value("${office.output-dir}")
  private String outputDir;

  public void write(CodeArtifact artifact, String projectName) {
    try {
      // 1. 기준폴더 + 프로젝트명 + filePath + fileName
      Path fullPath = Path.of(outputDir, projectName, artifact.filePath(), artifact.fileName());

      // 2. 그 파일이 들어갈 폴더(중간 경로 포함)를 전부 만든다
      Files.createDirectories(fullPath.getParent());

      // 3. 파일 쓰기
      Files.writeString(fullPath, artifact.fileContent());

      System.out.println("파일 저장 완료: " + fullPath);
    } catch (Exception e) {
      throw new RuntimeException("파일 저장 실패: " + artifact.fileName(), e);
    }
  }

}
