package com.example.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.User;
import com.example.demo.UserRepository;
import com.example.demo.common.ApiResponse;
import com.example.demo.dto.LoginResponseDTO;
import com.example.demo.dto.UserRequestDTO;
import com.example.demo.dto.UserResponseDTO;
import com.example.demo.exception.UnauthorizedException;
import com.example.demo.exception.UserNotFoundException;
import com.example.demo.mapper.UserMapper;
import com.example.demo.util.JwtUtil;
import com.example.demo.util.LoginRequestDTO;

import java.util.List;

@Service
public class UserService {
	
	
	@Autowired
	private BCryptPasswordEncoder passwordEncoder;
	//d“비밀번호는 저장할 때 암호화, 비교할 때 검증”

    private final UserRepository repo;
	private final UserMapper userMapper;
    
    public UserService(UserRepository repo, UserMapper userMapper) {
        this.repo = repo;
		this.userMapper = userMapper;
    }

    // 생성
    public UserResponseDTO create(UserRequestDTO dto) {
        User user = new User();
        user.setName(dto.getName());

        User saved = repo.save(user);

       // return new UserResponseDTO(saved.getId(), saved.getName());
        
        UserResponseDTO resTto = userMapper.toDto(saved);

        return resTto;
    }

    // 전체 조회
    public List<User> findAll() {
        return repo.findAll();
    }
    
    // 단건 조회
    public User findById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new UserNotFoundException("사용자를 찾을 수 없습니다"));
    }
    
    
    
    public UserResponseDTO signup(UserRequestDTO dto) {
        User user = new User();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        
        user.setRole("ROLE_USER"); //회원가입시 기본값
        
     //   user.setPassword(dto.getPassword()); // 나중에 암호화
        
        // 🔥 핵심  암호화
        user.setPassword(passwordEncoder.encode(dto.getPassword()));

        User saved = repo.save(user);
      //  return new UserResponseDTO(saved.getId(), saved.getName());
        
        UserResponseDTO resTto = userMapper.toDto(saved);

        return resTto;
               
    }
    
    
    public ApiResponse<LoginResponseDTO> login(LoginRequestDTO dto) {

        User user = repo.findByEmail(dto.getEmail())
                .orElseThrow(() -> new RuntimeException("USER_NOT_FOUND"));

        // 🔥 암호 검증
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new RuntimeException("INVALID_PASSWORD");
        }

        // 🔥 Access Token 생성
        String accessToken = JwtUtil.generateToken(user.getEmail(), user.getRole());

        // 🔥 Refresh Token 생성
        String refreshToken = JwtUtil.generateRefreshToken(user.getEmail());

        // 🔥 DB 저장 (핵심)
        user.setRefreshToken(refreshToken);
        repo.save(user);

        // 🔥 응답 반환
      //  return new LoginResponseDTO(accessToken, refreshToken);
        LoginResponseDTO responseDto = new LoginResponseDTO(accessToken, refreshToken);
        return ApiResponse.success(responseDto);
        
  
    }
    
    
    
    
    
   /** 
    public String refresh(String refreshToken) {
    	
    	System.out.println("1. 요청 RT = " + refreshToken);

        // 1️⃣ 토큰에서 email 추출
        String email = JwtUtil.getEmail(refreshToken);
        System.out.println("2. email = " + email);

        // 2️⃣ DB 조회
        User user = repo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("USER_NOT_FOUND"));
        
        System.out.println("3. DB RT = " + user.getRefreshToken());
        System.out.println("4. role = " + user.getRole());

        // 3️⃣ DB 저장된 Refresh Token과 비교
        if (!refreshToken.equals(user.getRefreshToken())) {
            throw new RuntimeException("INVALID_REFRESH_TOKEN");
        }

        // 4️⃣ 새 Access Token 발급
        String newAccessToken = JwtUtil.generateToken(user.getEmail(), user.getRole());
        System.out.println("5. newAccessToken 생성 완료");

        return newAccessToken;
    }
    */
    
    
    public ApiResponse<LoginResponseDTO> refresh(String refreshToken) {
    	
    	// 1. 토큰 null 체크
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new UnauthorizedException("TOKEN_MISSING");
        }
    	
        // 2. JWT 자체 검증
    	JwtUtil.validateRefreshToken(refreshToken); // 🔥 여기

        String email = JwtUtil.getEmail(refreshToken);

        User user = repo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("USER_NOT_FOUND"));

        
        // 3. DB 토큰 비교
        if (user.getRefreshToken() == null ||
            !refreshToken.equals(user.getRefreshToken())) {
           // throw new RuntimeException("INVALID_REFRESH_TOKEN");
        	throw new UnauthorizedException("REFRESH_TOKEN_MISMATCH");
        
        }

        // 4. 새 토큰 발급 (rotation)
        String newAccessToken = JwtUtil.generateToken(user.getEmail(), user.getRole());
        String newRefreshToken = JwtUtil.generateRefreshToken(user.getEmail());

        user.setRefreshToken(newRefreshToken);
        repo.save(user);

      //  return new LoginResponseDTO(newAccessToken, newRefreshToken);
        
        
        LoginResponseDTO responseDto = new LoginResponseDTO(newAccessToken, newRefreshToken);
        return ApiResponse.success(responseDto);
    }
    
    
    public ApiResponse<UserResponseDTO> getMe(String email) {

        User user = repo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("USER_NOT_FOUND"));

        UserResponseDTO dto = userMapper.toDto(user);

        return ApiResponse.success(dto);
    }
    
    
    //logout
    public void logout(String email) {
        User user = repo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("USER_NOT_FOUND"));

        user.setRefreshToken(null);
        repo.save(user);
    }
    
}