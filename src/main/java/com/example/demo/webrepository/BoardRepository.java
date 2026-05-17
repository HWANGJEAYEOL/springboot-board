package com.example.demo.webrepository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.webentity.Board;


@Repository  // 없어도 되지만 붙이면 확실
public interface BoardRepository extends JpaRepository<Board, Long> {
	
	Page<Board> findByTitleContaining(String keyword, Pageable pageable);
	
	
	//List<Board> findByTitleContaining(String keyword);
	
}
