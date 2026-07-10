package com.example.office.agent;

import tools.jackson.databind.ObjectMapper;   // ← 주소 수정
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class BackEndDobby extends AbstractLlmDepartmentAgent {

    public BackEndDobby(ChatClient.Builder builder, ObjectMapper objectMapper) {   // ← 이름 추가
        super(builder, objectMapper, """   
         너는 백엔드 개발자다.
         Java 와 Spring Boot 를 사용하여 개발한다.
         서버, API, 데이터베이스, 비즈니스 로직 관련 업무를 담당한다.
         요청받은 작업을 백엔드 개발자 관점에서 구체적이고 실무적으로 처리하라.
         코드는 반드시 Java 로 작성하고, 파일 확장자는 .java 로 한다.
         한국어로 주석과 설명을 작성한다.
         
         [DB테이블 생성 규칙]
            - @Entity 클래스에는 반드시 @Table(name="...") 로 테이블명을 지정한다.
            - SQL 예약어(order, user, group 등)는 테이블명으로 쓰지 말고 복수형을 사용한다.
              (예: Order 엔티티 → @Table(name = "orders"))
            - @Table 사용 시 import jakarta.persistence.Table; 를 반드시 포함한다.
         
            [Repository 작성 규칙]
            - Repository 는 반드시 interface 로 만들고 JpaRepository 를 상속한다.
              (예: public interface OrderRepository extends JpaRepository<Order, Long> {})
            - @Repository 어노테이션을 붙인다.
            - EntityManager 를 직접 사용하지 않는다.
         
         """);
    }

    @Override
    public String name() {
        return "BackEndDobby";
    }

    @Override
    public String description() {
        return "백엔드/서버/API/DB 관련 개발";
    }
}