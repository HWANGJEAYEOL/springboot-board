package com.example.demo.webdto;

import java.time.LocalDateTime;

import com.example.demo.webentity.Board;

import lombok.Getter;

public class BoardResponseDTO {

    private Long id;
    private String title;
    private String content;
    private String writer;
    private LocalDateTime createdAt;
    private String fileName;
    private String originalFileName;
    private String savedFileName;
    
    public BoardResponseDTO(Long id, String title, String content, String writer, LocalDateTime createdAt,String fileName
    		, String originalFileName, String savedFileName) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.writer = writer;
        this.createdAt = createdAt;
        this.fileName = fileName;
        this.originalFileName = originalFileName;
        this.savedFileName = savedFileName;
        
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public String getWriter() { return writer; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getFileName() { return fileName; }
    public String getOriginalFileName() { return originalFileName; }
    public String getSavedFileName() { return savedFileName; }

    public BoardResponseDTO(Board board) {
        this.id = board.getId();
        this.title = board.getTitle();
        this.content = board.getContent();
        this.writer = board.getWriter();
        this.createdAt = board.getCreatedAt();
        this.fileName = board.getFileName();  //이거는 이제 사용안함. 
        this.originalFileName = board.getOriginalFileName();
        this.savedFileName = board.getSavedFileName();
    }
}