package com.example.demo;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

import com.example.demo.User;
import com.example.demo.common.ApiResponse;
import com.example.demo.dto.LoginResponseDTO;
import com.example.demo.dto.UserRequestDTO;
import com.example.demo.dto.UserResponseDTO;
import com.example.demo.mapper.UserMapper;
import com.example.demo.service.UserService;
import com.example.demo.util.LoginRequestDTO;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;

@RestController
@RequestMapping("/users")
public class UserController {

   // private final UserRepository repo;
	
	private final UserService userService;
	private final UserMapper userMapper;

	public UserController(UserService userService, UserMapper userMapper) {
	    this.userService = userService;
		this.userMapper = userMapper;
	}

   

	@PostMapping
	public UserResponseDTO create(@RequestBody UserRequestDTO dto) {
	    return userService.create(dto);
	}

	@GetMapping
	public List<UserResponseDTO> list() {
	    return userService.findAll()
	            .stream()	          
	            .map(userMapper::toDto)
	            .toList();
	}
	
	
	@GetMapping("/{id}")
	public UserResponseDTO get(@PathVariable("id") Long id) {
	    User user = userService.findById(id);
	   // return new UserResponseDTO(user.getId(), user.getName());
	    
	    return userMapper.toDto(user);
	}
	
	
	
	@PostMapping("/signup")
	public ResponseEntity<ApiResponse<String>> signup(@RequestBody UserRequestDTO dto) {
	     userService.signup(dto);
	    
	    return ResponseEntity.ok(
                ApiResponse.success("SIGNUP_SUCCESS", null)
        );
	}
	
	
	@PostMapping("/login")
	public ResponseEntity<ApiResponse<LoginResponseDTO>>  login(@RequestBody LoginRequestDTO dto) {
	   // return userService.login(dto);
	    
	    return ResponseEntity.ok(
                userService.login(dto)
        );
	}
	
	
	
	/** @GetMapping("/me")
    public String me() {

		//“JWT는 인증 결과를 SecurityContext에 심어둔다”
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        // 🔥 콘솔 출력
        System.out.println("==== 인증 정보 ====");
        System.out.println("name: " + auth.getName());
        System.out.println("principal: " + auth.getPrincipal());
        System.out.println("authorities: " + auth.getAuthorities());

        return "check console";
    }  */
	
/**	@GetMapping("/me")
	public ResponseEntity<?> me(@AuthenticationPrincipal String email) {

	    User user = userService.getUserByEmail(email);

	    return ResponseEntity.ok(user);
	}
	*/
	
	@GetMapping("/me")
	public ResponseEntity<ApiResponse<UserResponseDTO>> me(
	        @AuthenticationPrincipal String email) {

	    return ResponseEntity.ok(
	            userService.getMe(email)
	    );
	}
	
	
	
	@GetMapping("/admin/test")
	public String admin() {
	    return "ADMIN OK";
	}

	@GetMapping("/users/test")
	public String user() {
	    return "USER OK";
	}
	
	
	
	
	
	
	
	
	/**
	@PostMapping("/refresh")
	public String refresh(@RequestBody Map<String, String> body) {
	    String refreshToken = body.get("refreshToken");
	    return userService.refresh(refreshToken);
	} **/
	
	
	@PostMapping("/refresh")
	public ResponseEntity<ApiResponse<LoginResponseDTO>> refresh(@RequestBody Map<String, String> body) {
		return ResponseEntity.ok(userService.refresh(body.get("refreshToken")));
	}
	
	
	
	
	//로그아웃 (Refresh 무효화)
/**	@PostMapping("/logout")
	public void logout(Authentication auth) {
	    userService.logout(auth.getName());
	}
	*/
	
	@PostMapping("/logout")
	public ResponseEntity<ApiResponse<String>> logout(@AuthenticationPrincipal String email) {

	    userService.logout(email);

	    return ResponseEntity.ok( ApiResponse.success("LOGOUT_SUCCESS", null));
	}
}
