package com.example.demo.webdto;


public class BoardRequestDTO {

    private String title;
    private String content;
    
    
 // 🔥 기본 생성자 필수
    public BoardRequestDTO() {}
    
    
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public String getContent() {
		return content;
	}
	public void setContent(String content) {
		this.content = content;
	}
    
    
    
}
