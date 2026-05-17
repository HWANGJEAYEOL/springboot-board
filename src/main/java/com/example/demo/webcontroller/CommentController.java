package com.example.demo.webcontroller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.CommentDto;
import com.example.demo.dto.CommentRequest;
import com.example.demo.service.CommentService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    // 댓글 등록
    @PostMapping("/comments")
    public void create(@RequestBody CommentRequest req) {
        commentService.create(req);
    }

    // 댓글 조회
    @GetMapping("/posts/{postId}/comments")
    public List<CommentDto> get(@PathVariable("postId") Long postId) {
        return commentService.getComments(postId);
    }
}
