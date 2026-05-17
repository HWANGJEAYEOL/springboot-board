package com.example.demo.webcontroller;

import com.example.demo.DemoApplication;

import java.io.File;
import java.net.URLEncoder;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.exception.UnauthorizedException;
import com.example.demo.webdto.BoardRequestDTO;
import com.example.demo.webdto.BoardResponseDTO;
import com.example.demo.webentity.Board;
import com.example.demo.webservice.BoardService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;



@RestController
@RequestMapping("/board")
@RequiredArgsConstructor
public class BoardController {

    private final DemoApplication demoApplication;
	private final BoardService service;
    

   /* @GetMapping("/list")
    public List<BoardResponseDTO> list() {

        return service.findAll()
                .stream()
                .map(BoardResponseDTO::new)
                .toList();
    }*/
    
    @GetMapping("/list")
    public Page<BoardResponseDTO> list(
            @RequestParam(name = "keyword", required = false) String keyword,
            @PageableDefault(size = 5) Pageable pageable) {

        return service.findAll(keyword, pageable);
    }
    
   
 
    
 /*   @GetMapping("/{id}")
    public BoardResponseDTO detail(@PathVariable("id") Long id) {

        Board board = service.findById(id);

        return new BoardResponseDTO(board);
    }
    */
    

    @PostMapping
    public BoardResponseDTO write(
    		//@RequestBody BoardRequestDTO dto,
    		//Authentication auth, 
    		//HttpServletRequest req
    		 @RequestParam("title") String title,
    	     @RequestParam("content") String content,
    	     @RequestParam(value = "file", required = false) MultipartFile file,
    	     Authentication auth,
    	     HttpServletRequest req    		
    		) {
    	
    	
    	    System.out.println("🔥 URI = " + req.getRequestURI());
    	    System.out.println("🔥 auth = " + auth);

    	    String email = (auth != null) ? auth.getName() : "NULL";

    	    System.out.println("🔥 email = " + email);
    	
    	
    	System.out.println("작성자 = " + auth.getName());
//    	String email = auth.getName(); 
        Board board = new Board();
        board.setTitle(title);
        board.setContent(content);
        board.setWriter(email);
        board.setCreatedAt(LocalDateTime.now());

        
        
     /* =========================
        🔥 파일 업로드 처리
     ========================= */
     if (file != null && !file.isEmpty()) {

         try {

             //String fileName = file.getOriginalFilename();
             
             String originalFileName = file.getOriginalFilename();

             String uuid = UUID.randomUUID().toString();

             String savedFileName = uuid + "_" + originalFileName;
             
             
             
             String uploadPath = "C:/upload";

             File uploadDir = new File(uploadPath);

             if (!uploadDir.exists()) {
                 uploadDir.mkdirs();
             }

             File dest = new File(uploadDir, savedFileName);

             file.transferTo(dest);

             board.setOriginalFileName(originalFileName);
             board.setSavedFileName(savedFileName);

             System.out.println("🔥 업로드 완료 = " + originalFileName);

         } catch (Exception e) {

             e.printStackTrace();

             throw new RuntimeException("파일 업로드 실패");
         }
     }
        
        
        
        
        Board saved = service.save(board);

        return new BoardResponseDTO(saved);
    }
    
    
    
    
    
    
    
    
    @GetMapping("/download/{fileName}")
    public ResponseEntity<Resource> download(
            @PathVariable("fileName") String fileName
    ) {

        try {

            String uploadPath = "C:/upload";

            Path path = Paths.get(uploadPath, fileName);

            Resource resource = new UrlResource(path.toUri());
            
            
            String encodedFileName = URLEncoder.encode(fileName, "UTF-8")
                    .replaceAll("\\+", "%20");

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename*=UTF-8''" + encodedFileName)
                    .body(resource);

        } catch (Exception e) {

            e.printStackTrace();

            throw new RuntimeException("다운로드 실패");
        }
    }

 
    
    
    //수정 API_2026.05.2
/*    @PutMapping("/{id}")
    public BoardResponseDTO update(@PathVariable("id") Long id,
                                   @RequestBody BoardRequestDTO dto,
                                   @AuthenticationPrincipal String email) {
    	
    	
    	

        Board board = service.findById(id);
        
        
        System.out.println("요청자 = " + email);
    	System.out.println("작성자 = " + board.getWriter());

        // 🔐 작성자 체크
        if (!board.getWriter().equals(email)) {
            throw new UnauthorizedException("NO_PERMISSION");
        }

        board.setTitle(dto.getTitle());
        board.setContent(dto.getContent());

        return new BoardResponseDTO(service.save(board));
    }
    */
    //삭제 API_2026.05.2
  /*  @DeleteMapping("/{id}")
    public String delete(@PathVariable("id") Long id,
                         @AuthenticationPrincipal String email) {

        Board board = service.findById(id);

        // 🔐 작성자 체크
        if (!board.getWriter().equals(email)) {
            throw new UnauthorizedException("NO_PERMISSION");
        }

        service.delete(id);

        return "DELETE_SUCCESS";
    }
    
    */
    
    
    
    
    
    
    
    @GetMapping("/{id}")
    public BoardResponseDTO getBoard(@PathVariable("id") Long id) {
        return service.getBoard(id);
    }
    
  
    
    
  /**  @PutMapping("/{id}")
    public void updateBoard(@PathVariable("id") Long id,
                            @RequestBody BoardRequestDTO dto,
                            Authentication auth) {
    	   System.out.println("updateBoard auth = " + auth.getName());
        String loginUser = auth.getName();  // 🔥 핵심
        service.updateBoard(id, dto, loginUser);
    }  */
    
    
    @PutMapping("/{id}")
    public void updateBoard(

            @PathVariable("id") Long id,

            @RequestParam("title") String title,
            @RequestParam("content") String content,

            @RequestParam(value = "file", required = false)
            MultipartFile file,

            Authentication auth
    ) {

        System.out.println("updateBoard auth = "
                + auth.getName());

        String loginUser = auth.getName();

        service.updateBoard(
                id,
                title,
                content,
                file,
                loginUser
        );
    }
    
    
    
    
    @DeleteMapping("/{id}")
    public void deleteBoard(@PathVariable("id") Long id,
                            Authentication auth) {

        String loginUser = auth.getName();
        service.deleteBoard(id, loginUser);
    }
    
}
