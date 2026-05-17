package com.example.demo.dto;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter
public class CommentRequest {
    private Long postId;
    private Long parentId;
    private String content;
   // private String writer;  작성자 UI에서 받지 않고 서버에서 처리
}
