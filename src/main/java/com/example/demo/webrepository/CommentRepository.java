package com.example.demo.webrepository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.webentity.Comment;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByPostId(Long postId);
    
}
