# 분실물 찾기 게시판

Spring Boot, JPA, MariaDB, JWT, Vue 3, Vite, Pinia, Axios를 사용한 분실물 찾기 게시판입니다.

## 폴더 구조

- `src`: Spring Boot 백엔드
- `frontend`: Vue 3 프론트엔드
- `docs/database.sql`: MariaDB 테이블 설계 참고 SQL
- `build.gradle`, `settings.gradle`, `gradlew.bat`: Gradle 실행 파일

## 포함 기능

- REST API: `/api/lost-items` 기준 목록, 상세, 등록, 수정, 삭제
- MariaDB + JPA: `users`, `lost_items`, `comments` 테이블 Entity 매핑
- Service 레이어: 게시글 작성자만 수정/삭제 가능하도록 권한 체크
- Controller: JSON 요청/응답 처리
- Vue 컴포넌트: Header, Footer, 목록, 상세, 댓글, 등록/수정, 로그인/회원가입
- Vue 문법: `v-model` 폼 입력, `v-for` 목록 렌더링
- Pinia: 로그인 사용자와 JWT 토큰 관리
- Axios: API 호출, 요청 인터셉터에서 토큰 자동 첨부
- 접근 제어: 로그인하지 않은 사용자는 등록/수정 페이지 접근 시 로그인 페이지로 이동

## 데이터베이스 준비

MariaDB에서 데이터베이스를 먼저 생성합니다.

```sql
CREATE DATABASE lost_found_board DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

기본 접속 정보는 [application.yml](</C:/Users/HP/db/work/src/main/resources/application.yml>)에 있습니다.

```yaml
spring:
  datasource:
    url: jdbc:mariadb://localhost:3306/lost_found_board
    username: root
    password: springtime
```

비밀번호가 다르면 `application.yml`을 수정하거나 환경 변수로 실행하세요.

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="springtime"
.\gradlew.bat bootRun
```

`ddl-auto: update` 설정이라 백엔드가 실행되면 `users`, `lost_items`, `comments` 테이블은 자동 생성됩니다.
테이블 구조는 [docs/database.sql](</C:/Users/HP/db/work/docs/database.sql>)에도 정리해두었습니다.

## 실행

백엔드:

```powershell
cd C:\Users\HP\db\work
.\gradlew.bat bootRun
```

프론트엔드:

```powershell
cd C:\Users\HP\db\work\frontend
npm install
npm run dev
```

프론트 주소는 `http://localhost:5173`입니다.

## API

- `POST /api/auth/register`: 회원가입
- `POST /api/auth/login`: 로그인 및 JWT 발급
- `GET /api/lost-items`: 분실물 게시글 목록
- `GET /api/lost-items/{id}`: 분실물 게시글 상세
- `POST /api/lost-items`: 분실물 게시글 등록, 로그인 필요
- `PUT /api/lost-items/{id}`: 분실물 게시글 수정, 작성자만 가능
- `DELETE /api/lost-items/{id}`: 분실물 게시글 삭제, 작성자만 가능
- `GET /api/lost-items/{id}/comments`: 댓글 목록
- `POST /api/lost-items/{id}/comments`: 댓글 작성, 로그인 필요
- `DELETE /api/lost-items/{id}/comments/{commentId}`: 댓글 삭제, 작성자만 가능
