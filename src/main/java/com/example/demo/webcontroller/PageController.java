package com.example.demo.webcontroller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/login-page")
    public String loginPage() {
        return "login"; // login.html
    }
    
    
    @GetMapping("/board")
    public String board() {
        return "board"; //board.html
    }
    
    
    @GetMapping("/board-detail")
    public String detailPage() {
        System.out.println("🔥 상세페이지 컨트롤러 진입");
        return "board-detail";
    }
}
