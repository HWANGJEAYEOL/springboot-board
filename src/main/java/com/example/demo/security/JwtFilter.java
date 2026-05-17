package com.example.demo.security;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Collections;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import com.example.demo.exception.UnauthorizedException;
import com.example.demo.util.JwtUtil;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.web.filter.OncePerRequestFilter;

public class JwtFilter extends  OncePerRequestFilter {
	
	@Override
	protected void doFilterInternal(HttpServletRequest request,
	                               HttpServletResponse response,
	                               FilterChain chain)
	        throws ServletException, IOException {

   // @Override
   // public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
    //        throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        
        HttpServletResponse res = (HttpServletResponse) response;
        
        
        
        System.out.println("FILTER URI = " + req.getRequestURI());
        System.out.println("Authorization = " + req.getHeader("Authorization"));
        
        
        String path = req.getRequestURI();
        System.out.println("FILTER PATH = " + path);
        
        // 🔥 1. 먼저 통과 URL
        if (
            path.equals("/users/login") ||
            path.equals("/users/signup") ||
            path.equals("/users/refresh") ||
            path.startsWith("/login-page") ||
            path.startsWith("/css") ||
            path.startsWith("/js") ||
            path.startsWith("/favicon.ico") ||
            (path.equals("/board") && req.getMethod().equals("GET")) ||           
            path.equals("/board/write") ||
            path.equals("/board-detail") ||

            (path.matches("^/board/\\d+$") && req.getMethod().equals("GET"))   
        ) {   System.out.println("111111111111111111111111111111111");
            chain.doFilter(request, response);
            return;
        }
        
        
        
       // 2️⃣ 여기 추가
        String authHeader = req.getHeader("Authorization");
        
        
        
        
        
        // 🔥 토큰 없으면 그냥 통과       댓글기능 테스트로 인해 임시 토큰 없어도 전부 통과
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
        	chain.doFilter(request, response);
            return;
        }
        
        
        
        

        if (authHeader == null) {

            // 🔥 GET 요청이면 그냥 통과 (페이지용)
            if ("GET".equals(req.getMethod())) {
                chain.doFilter(request, response);
                return;
            }

            // ❌ API는 막기
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.getWriter().write("TOKEN_MISSING");
            return;
        }
        
        
/**  
        
        // 🔥 여기 추가
        String path = req.getRequestURI();
        System.out.println("FILTER PATH = " + path);
        //로그인/회원가입은 인증 전에 쓰는 API라서 예외 처리
        if (path.equals("/users/login") || path.equals("/users/signup")|| path.equals("/users/refresh")
        		 || path.startsWith("/login-page")
        		 || path.startsWith("/css")
        		 || path.startsWith("/js")
        		 || path.startsWith("/favicon.ico")
        		 || path.equals("/board")
        		 || path.equals("/board-detail")        		
        		 || path.equals("/board/write") 
        		 || // 🔥 상세 조회만 허용 (숫자 ID만)
        		 (path.matches("^/board/\\d+$") && req.getMethod().equals("GET"))// 🔥 핵심	
        		 
        		
        		) {         System.out.println("111111111111111111111111111111111");
            chain.doFilter(request, response);   System.out.println("2222222222222222222222222222");
            return;
        }  **/

       // 🔥 아래는 기존 코드
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            try {
            	
            	
            	Claims claims = JwtUtil.parseClaims(token);

            	String email = claims.getSubject();
            	String role = claims.get("role", String.class);
            			
            			
            			
               // String email = JwtUtil.getEmail(token);
                System.out.println("인증된 사용자: " + email);
                
               // String role = JwtUtil.getRole(token);  // 🔥 추가
                
                System.out.println("ROLE = " + role);
                
                // 🔥 Spring Security에 인증 등록  [JWT 필터를 Security에 붙이기]
                UsernamePasswordAuthenticationToken authentication =
                   //     new UsernamePasswordAuthenticationToken(email, null, Collections.emptyList());
                		  new UsernamePasswordAuthenticationToken(email, null,  Collections.singletonList(new SimpleGrantedAuthority(role)));
                SecurityContextHolder.getContext().setAuthentication(authentication);
                
                
            } catch (JwtException  e) {
               // throw new UnauthorizedException("INVALID_TOKEN");
            	
            	
                res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                res.setContentType("application/json;charset=UTF-8");
                res.getWriter().write("INVALID_TOKEN");
                return;
            	
            	
            }
        } else {
           // throw new UnauthorizedException("TOKEN_MISSING");
        	
        	res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        	res.getWriter().write("TOKEN_MISSING");
        	return;
        }

        chain.doFilter(request, response);
    }
}
