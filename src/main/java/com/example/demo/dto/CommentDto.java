package com.example.demo.dto;

import java.util.ArrayList;
import java.util.List;

import com.example.demo.webentity.Comment;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter
public class CommentDto {

    private Long id;
    private Long parentId;
    private String content;
    private String writer;
    private List<CommentDto> children = new ArrayList<>();

    public CommentDto(Comment c) {
        this.id = c.getId();
        this.parentId = c.getParentId();
        this.content = c.getContent();
        this.writer = c.getWriter();
    }
}
