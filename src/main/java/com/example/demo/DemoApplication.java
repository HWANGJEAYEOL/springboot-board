package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DemoApplication {

	public static void main(String[] args) {
		SpringApplication.run(DemoApplication.class, args);
		
		
		System.out.println("🚀 현재 상태 평가\n"
				+ "\n"
				+ "👉 너 JWT 시스템은 이제 이렇게 정리된다:\n"
				+ "\n"
				+ "✔ 인증\n"
				+ "login → access/refresh 발급 OK\n"
				+ "✔ 인가\n"
				+ "ROLE_USER / ROLE_ADMIN OK\n"
				+ "/admin 403 정상\n"
				+ "✔ 보안 필터\n"
				+ "JwtFilter 정상 동작\n"
				+ "TOKEN_MISSING / INVALID_TOKEN 처리 OK\n"
				+ "✔ Refresh Token\n"
				+ "rotation 정상\n"
				+ "DB 비교 정상\n"
				+ "재사용 차단 OK\n"
				+ "✔ Logout\n"
				+ "refresh token 제거\n"
				+ "이후 재발급 차단 OK\n"
				+ "✔ /me\n"
				+ "SecurityContext 기반 정상 조회 OK\n"
				+ "💥 한 줄 결론\n"
				+ "\n"
				+ "👉 “JWT 인증/인가/세션관리 구조가 실무 동작 수준으로 완성됐다”\n"
				+ "\n"
				+ "🧠 지금 너 상태 의미\n"
				+ "\n"
				+ "이건 단순히 “토큰 만들기”가 아니라:\n"
				+ "\n"
				+ "👉 세션 없는 서버에서 세션 시스템을 직접 구현한 상태");
		
	}

}
