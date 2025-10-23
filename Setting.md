

## 🌎 `/global` 패키지 상세 설명

---

### 1. `/aop`
(Aspect-Oriented Programming, 관점 지향 프로그래밍)

* **`LoggingAspect.java`**
    * **역할**: 📝 애플리케이션 전반의 **로그(Log)**를 자동으로 기록하는 클래스입니다.
    * **작동 방식**: `@Around`나 `@Before` 같은 어노테이션을 사용해 "모든 컨트롤러의 메서드가 실행되기 전"이나 "모든 서비스 메서드가 실행될 때" 같은 특정 시점을 지정합니다. 이 시점에 자동으로 실행되어 어떤 메서드가 호출되었는지, 파라미터는 무엇인지 등을 로그로 남겨 디버깅을 쉽게 만듭니다.

---

### 2. `/config`
(Configuration, 설정)

* **`SecurityConfig.java`**
    * **역할**: 🔒 Spring Security(스프링 보안)의 **핵심 설정**을 담당합니다.
    * **주요 기능**:
        1.  **세션 정책 설정**: JWT를 사용하기 위해 세션을 생성하지 않는 `STATELESS` (무상태)로 설정합니다.
        2.  **URL 접근 제어**: `/api/auth/**` (로그인/회원가입)는 모두 허용, `/api/admin/**` (관리자)은 `ADMIN` 권한만 허용, 나머지 `/api/**`는 `USER` 권한(인증)이 필요하도록 설정합니다.
        3.  **필터 등록**: 우리가 만든 `JwtAuthenticationFilter`를 Spring Security 필터 체인에 등록합니다.
        4.  **`PasswordEncoder` 등록**: 비밀번호 암호화에 사용할 `BCryptPasswordEncoder`를 빈(Bean)으로 등록합니다.

* **`JpaConfig.java`**
    * **역할**:  auditing(감시) 기능을 활성화합니다.
    * **주요 기능**: `@EnableJpaAuditing` 어노테이션을 추가하여, `BaseTimeEntity`에 있는 `@CreatedDate`, `@LastModifiedDate` 어노테이션이 자동으로 동작하도록 만듭니다.

* **`MailConfig.java`**
    * **역할**: 📧 **이메일 발송**에 필요한 설정을 합니다.
    * **주요 기능**: `JavaMailSender` 인터페이스를 빈으로 등록합니다. `application-local.yml`에 있는 Gmail/SMTP 서버 주소, 포트, 계정 정보 등을 읽어와 메일 서버와 연결을 구성합니다.

* **`WebConfig.java`**
    * **역할**: 🌐 웹(MVC) 관련 공통 설정을 합니다.
    * **주요 기능**: **CORS (Cross-Origin Resource Sharing)** 설정을 담당합니다. 프론트엔드 서버(예: `localhost:3000`)에서 백엔드 서버(`localhost:8080`)로 보내는 API 요청을 브라우저가 차단하지 않도록 허용해 줍니다.

---

### 3. `/common`
(공통 객체)

* **`BaseTimeEntity.java`**
    * **역할**: ⏰ **생성 시간**(`createdAt`)과 **수정 시간**(`updatedAt`) 필드를 공통으로 관리하는 **추상 클래스**입니다.
    * **작동 방식**: `Post`, `Comment` 등 시간 기록이 필요한 엔티티가 이 클래스를 `extends` (상속) 받습니다. `@MappedSuperclass` 어노테이션 덕분에 DB 테이블에는 이 필드들이 포함되며, `JpaConfig`의 `@EnableJpaAuditing` 설정에 따라 JPA가 자동으로 값을 채워줍니다.

---

### 4. `/exception`
(예외 처리)

* **`GlobalExceptionHandler.java`**
    * **역할**: 🚨 애플리케이션 전역에서 발생하는 **모든 예외를 가로채는** 클래스입니다.
    * **작동 방식**: `@RestControllerAdvice` 어노테이션이 붙어있어, 컨트롤러에서 예외가 터지면(throw) 이 클래스가 대신 받습니다. `@ExceptionHandler`를 사용해 특정 예외(예: `CustomException`, `@Valid` 실패 시 `MethodArgumentNotValidException`)를 잡아내어, 미리 정의된 `ErrorResponse` 형태로 사용자에게 일관된 오류 메시지를 반환합니다.

* **`CustomException.java`**
    * **역할**: 🙋‍♂️ 우리가 직접 정의하는 **비즈니스 예외 클래스**입니다.
    * **작동 방식**: `RuntimeException`을 상속받습니다. 서비스 로직에서 "해당 유저를 찾을 수 없습니다" 또는 "비밀번호가 일치하지 않습니다" 같은 예외 상황이 발생했을 때, `ErrorCode`와 함께 이 예외를 `throw` 합니다.

* **`ErrorCode.java`**
    * **역할**: 🔢 **오류 코드와 메시지**를 미리 정의해둔 **`enum`** (열거형) 클래스입니다.
    * **예시**: `USER_NOT_FOUND("404", "사용자를 찾을 수 없습니다.")`, `INVALID_PASSWORD("400", "비밀번호가 틀렸습니다.")` 처럼 오류 상황을 코드로 관리합니다.

* **`ErrorResponse.java`**
    * **역할**: 📤 **클라이언트에게 반환할 오류 응답**의 형식을 정의하는 **DTO**입니다.
    * **예시**: `GlobalExceptionHandler`가 `ErrorCode`를 바탕으로 이 객체를 생성하여 `{"status": 404, "code": "USER_NOT_FOUND", "message": "사용자를 찾을 수 없습니다."}` 같은 JSON 형태로 응답합니다.

---

### 5. `/jwt`
(JSON Web Token)

* **`JwtTokenProvider.java`**
    * **역할**: 🎟️ **JWT의 생성, 검증, 정보 추출**을 전담하는 핵심 유틸리티 클래스입니다.
    * **주요 기능**:
        1.  **토큰 생성**: 로그인 성공 시, 사용자 ID와 권한 정보를 담아 JWT를 생성합니다. (`application-local.yml`의 비밀 키로 서명)
        2.  **토큰 검증**: `JwtAuthenticationFilter`가 넘겨준 토큰이 위조되지 않았는지, 만료되지는 않았는지 비밀 키를 사용해 검증합니다.
        3.  **정보 추출**: 유효한 토큰에서 사용자 정보(예: `userId`)를 꺼내 `Authentication` 객체로 만들어 반환합니다.

---

### 6. `/mail`
(메일 서비스)

* **`MailService.java`**
    * **역할**: ✉️ **실제 이메일을 발송**하는 비즈니스 로직을 담은 `@Service` 클래스입니다.
    * **작동 방식**: `AuthService` 등 다른 서비스에서 이메일 주소와 내용을 받아, `MailConfig`에 등록된 `JavaMailSender`를 사용해 실제 메일 발송을 실행합니다. (예: 회원가입 인증 링크 발송)

---

### 7. `/security`
(Spring Security 인증)

* **`JwtAuthenticationFilter.java`**
    * **역할**: 🚦 **모든 API 요청의 맨 앞에서 토큰을 검사**하는 Spring Security **필터**입니다.
    * **작동 방식**: `SecurityConfig`에 등록되어, `Request`가 들어올 때마다 헤더(Header)에서 `Authorization: Bearer <JWT>` 토큰을 꺼냅니다. `JwtTokenProvider`에게 이 토큰의 검증을 요청하고, 검증에 성공하면 사용자 정보를 **`SecurityContextHolder`**에 저장합니다. (저장된 정보는 `@AuthenticationPrincipal` 등으로 꺼내 씀)

* **`UserDetailsServiceImpl.java`**
    * **역할**: 👤 Spring Security의 `UserDetailsService` 인터페이스를 구현한 클래스입니다.
    * **작동 방식**: Spring Security가 로그인 인증을 시도하거나(`AuthService`의 `authenticate`), `JwtTokenProvider`가 토큰에서 추출한 `userId`로 실제 사용자 정보를 조회할 때 호출됩니다. `UserRepository`를 사용해 DB에서 `User` 정보를 가져와 `CustomUserDetails` 객체로 변환해 반환합니다.

* **`CustomUserDetails.java`**
    * **역할**: 👩‍💻 Spring Security의 `UserDetails` 인터페이스를 구현한 클래스입니다.
    * **작동 방식**: 인증된 사용자의 **정보(Principal)**를 담는 객체입니다. `User` 엔티티 객체를 감싸고, Spring Security가 필요로 하는 `getUsername()`(우리는 email), `getPassword()`, `getAuthorities()`(권한) 등의 메서드를 구현합니다. `SecurityContextHolder`에 최종적으로 저장되는 객체입니다.

### src/main/resources 디렉토리에는 웹페이지 렌더링과 정적 리소스를 위한 파일들이 있습니다.

/static 디렉토리는 🌐 정적(Static) 파일을 보관하는 루트입니다. 이곳의 파일들은 서버 로직을 거치지 않고 브라우저에 그대로 전송됩니다. 하위에는 🎨 /static/css (웹페이지 스타일 파일), 🖱️ /static/js (버튼 클릭 등 상호작용을 처리하는 JavaScript 파일), 그리고 🖼️ /static/images (로고, 아이콘 등 이미지 파일)가 있습니다.

/templates 디렉토리는 📄 **템플릿 엔진(Thymeleaf 등)**이 사용할 HTML 파일들을 보관하는 루트입니다. 서버 데이터를 HTML에 동적으로 채워넣어(SSR) 사용자에게 보여줍니다.

/templates/common: 🧩 모든 페이지에서 공통으로 사용되는 header.html, footer.html 같은 공통 레이아웃 파일이 위치합니다.

/templates/auth: 🔑 '로그인', '회원가입' 폼 등 인증 관련 페이지입니다.

/templates/user: 👤 '내 프로필 조회', '프로필 수정' 등 마이페이지 관련 페이지입니다.

/templates/posts: 📰 '게시글 목록', '상세 조회', '작성 폼' 등 게시글 관련 페이지입니다.

/templates/admin: 👑 '회원 관리', '게시판 관리' 등 관리자 전용 페이지입니다.

/templates/mail: ✉️ MailService가 이메일을 발송할 때 사용하는 이메일 템플릿 양식이며, 그 안의 **verification.html**은 ✅ 회원가입 시 발송되는 이메일 인증용 템플릿입니다.

index.html: 🏠 사용자가 사이트(localhost:8080/)에 처음 접속했을 때 보게 되는 메인(루트) 페이지입니다.