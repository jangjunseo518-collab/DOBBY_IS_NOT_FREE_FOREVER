# 가상 오피스 에이전트 (office-agents)

Spring Boot 4 + Spring AI 2.0 + JDK 17 + Gradle 로 만든 멀티 에이전트 뼈대.
관리자(Manager)가 업무를 받아 부서(Department Agent)에 배분한다.

- 비용: **0원** (Groq 무료 티어 사용, 신용카드 불필요)
- 현재 부서: 개발A(백엔드) · 개발B(프론트) — 자유롭게 추가 가능
- 라우팅: 지금은 고정 규칙 → 나중에 LLM 라우팅으로 교체 가능한 구조

## 1. 준비물

- JDK 17 (이미 설치돼 있음)
- Groq 무료 API 키 → https://console.groq.com 에서 발급 (카드 X)

## 2. API 키 설정

발급받은 키를 환경변수로 넣는다. (코드/설정에 직접 박지 말 것)

```bash
export GROQ_API_KEY="여기에_발급받은_키"
```

## 3. 실행

프로젝트 폴더에서 (네 로컬 Gradle 사용):

```bash
gradle bootRun
```

처음 실행이면 Gradle 이 Spring Boot 4 / Spring AI 2.0 의존성을 내려받느라
시간이 좀 걸린다. `Started OfficeApplication` 이 뜨면 준비 완료. (8080 포트)

> 참고: `./gradlew` 래퍼를 쓰고 싶으면 한 번만 `gradle wrapper` 를 실행하면
> 래퍼 파일이 생성된다. 이후엔 `./gradlew bootRun` 으로 실행 가능.
> (또는 처음부터 https://start.spring.io 에서 생성하면 래퍼가 포함돼 있음)

## 4. 써보기

부서 목록 확인:

```bash
curl http://localhost:8080/departments
# ["BackEndDobby","ForntEndDobby"]
```

업무 배분 (백엔드로 감):

```bash
curl -X POST http://localhost:8080/assign \
  -H "Content-Type: application/json" \
  -d '{"task": "회원가입 API 만들어줘"}'
```

업무 배분 (프론트로 감 — "화면" 키워드 감지):

```bash
curl -X POST http://localhost:8080/assign \
  -H "Content-Type: application/json" \
  -d '{"task": "로그인 화면 UI 만들어줘"}'
```

응답 예: `{"department":"FrontEndDobby","result":"..."}`

## 5. 확장하기

### 부서 추가 (예: 기획 부서)
`agent/` 에 클래스 하나만 추가하면 끝. 관리자 코드는 안 건드림.

```java
@Component
public class PlannerAgent extends AbstractLlmDepartmentAgent {
    public PlannerAgent(ChatClient.Builder builder) {
        super(builder, "너는 기획자다. ...");
    }
    public String name() { return "planner"; }
    public String description() { return "기획/요구사항 정리"; }
}
```
(고정 규칙 라우터를 쓴다면 `RuleBasedRouter` 에 이 부서로 보낼 규칙만 한 줄 추가)

### 라우팅을 LLM 판단으로 교체
1. `RuleBasedRouter` 의 `@Primary` 제거
2. `LlmRouter` 에 `@Primary` 추가

관리자·부서 코드는 그대로. 라우팅만 "AI 판단"으로 바뀐다.

### 무료 티어 여러 개로 확장 (폴백)
뼈대가 안정되면, `application.yml` 에서 제공자를 바꾸거나,
LLM 호출부를 감싸 "한 곳 막히면 다른 곳으로" 넘기는 폴백을 추가한다.
Groq(1순위) → Gemini(2순위) 식.

## 모델 바꾸기
`application.yml` 의 `model` 값만 수정. Groq 콘솔에서 사용 가능한 모델명을 확인할 것
(무료 티어는 모델별 하루 토큰 한도가 다름).
