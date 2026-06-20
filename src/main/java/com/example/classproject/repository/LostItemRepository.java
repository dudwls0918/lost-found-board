package com.example.classproject.repository;

import com.example.classproject.domain.LostItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LostItemRepository extends JpaRepository<LostItem, Long> {

    List<LostItem> findByAuthorUsernameOrderByCreatedAtDesc(String username);
}
