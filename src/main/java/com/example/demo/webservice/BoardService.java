package com.example.demo.webservice;

import java.io.File;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.webdto.BoardRequestDTO;
import com.example.demo.webdto.BoardResponseDTO;
import com.example.demo.webentity.Board;
import com.example.demo.webrepository.BoardRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BoardService {

    private final BoardRepository repo;
    

   /* public List<Board> findAll() {
        return repo.findAll();
    }*/
    
    public Page<BoardResponseDTO> findAll(String keyword, Pageable pageable) {

        Page<Board> page;

        if (keyword == null || keyword.isBlank()) {
            page = repo.findAll(pageable);
        } else {
            page = repo.findByTitleContaining(keyword, pageable);
        }

        return page.map(BoardResponseDTO::new);
    }
    
    

    public Board findById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("BOARD_NOT_FOUND"));
    }

    public Board save(Board board) {
        return repo.save(board);
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }
    
    
    
    
    public BoardResponseDTO getBoard(Long id) {

        Board board = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("글 없음"));

        return new BoardResponseDTO(
                board.getId(),
                board.getTitle(),
                board.getContent(),
                board.getWriter(),
                board.getCreatedAt(),
                board.getFileName(),
                board.getOriginalFileName(),
                board.getSavedFileName()
        );
    }
    
    //수정 - 작성자만 수정 가능
    public void updateBoard(

            Long id,
            String title,
            String content,
            MultipartFile file,
            String loginUser
    ) {

        try {

            Board board = repo.findById(id)
                    .orElseThrow(() ->
                            new RuntimeException("글 없음"));

            /* =========================
               🔥 작성자 검증
            ========================= */
            if (!board.getWriter().equals(loginUser)) {
                throw new RuntimeException("수정 권한 없음");
            }

            board.setTitle(title);
            board.setContent(content);

            /* =========================
               🔥 새 파일 업로드 시
            ========================= */
            if (file != null && !file.isEmpty()) {

                // 기존 파일 삭제
                if (board.getSavedFileName() != null) {

                    File oldFile = new File(
                            "C:/upload/" + board.getSavedFileName()
                    );

                    if (oldFile.exists()) {

                        boolean deleted = oldFile.delete();

                        System.out.println(
                                "🔥 기존 파일 삭제 = " + deleted
                        );
                    }
                }

                // 새 파일 저장
                String originalFileName =
                        file.getOriginalFilename();

                String uuid = UUID.randomUUID().toString();

                String savedFileName =
                        uuid + "_" + originalFileName;

                File dest = new File(
                        "C:/upload/" + savedFileName
                );

                file.transferTo(dest);

                // DB 저장
                board.setOriginalFileName(originalFileName);

                board.setSavedFileName(savedFileName);

                System.out.println(
                        "🔥 새 파일 저장 완료"
                );
            }

            repo.save(board);

        } catch (Exception e) {

            e.printStackTrace();

            throw new RuntimeException("게시글 수정 실패");
        }
    }
    
    
    //삭제 - 작성자만 삭제 가능
    public void deleteBoard(Long id, String loginUser) {

        Board board = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("글 없음"));

        // 🔥 핵심
        if (!board.getWriter().equals(loginUser)) {
            throw new RuntimeException("삭제 권한 없음");
        }
        
        
     /* =========================
        🔥 파일 삭제 추가
     ========================= */
     if (board.getSavedFileName() != null) {

         File file = new File(
                 "C:/upload/" + board.getSavedFileName()
         );

         if (file.exists()) {

             boolean deleted = file.delete();

             System.out.println("🔥 파일 삭제 결과 = " + deleted);
         }
     }

        repo.delete(board);
    }
    
}
