package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.demo.dto.CommentDto;
import com.example.demo.dto.CommentRequest;
import com.example.demo.webentity.Comment;
import com.example.demo.webrepository.CommentRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;

    // 댓글 저장
    public void create(CommentRequest req) {
        Comment c = new Comment();
        c.setPostId(req.getPostId());
        c.setParentId(req.getParentId());
        c.setContent(req.getContent());
        
        // 🔥 여기서 로그인 사용자 가져오기
        String user = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();
        
        c.setWriter(user);
        c.setCreatedAt(LocalDateTime.now());

        commentRepository.save(c);
    }

    // 댓글 조회 (트리 구조)
    public List<CommentDto> getComments(Long postId) {
        List<Comment> comments = commentRepository.findByPostId(postId);

        Map<Long, CommentDto> map = new HashMap<>();
        List<CommentDto> result = new ArrayList<>();

        // 1. map 세팅
        for (Comment c : comments) {
            map.put(c.getId(), new CommentDto(c));
        }

        // 2. 트리 구성
        for (Comment c : comments) {
            CommentDto dto = map.get(c.getId());

            if (c.getParentId() == null) {
                result.add(dto);
            } else {
                CommentDto parent = map.get(c.getParentId());
                if (parent != null) {
                    parent.getChildren().add(dto);
                }
            }
        }

        return result;
    }
}
