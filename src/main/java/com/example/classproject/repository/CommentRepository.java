package com.example.classproject.repository;

import com.example.classproject.domain.Comment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByLostItemIdOrderByCreatedAtAsc(Long lostItemId);

    void deleteByLostItemId(Long lostItemId);
}
