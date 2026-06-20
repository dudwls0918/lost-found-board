package com.example.classproject.service;

import com.example.classproject.domain.Comment;
import com.example.classproject.domain.LostItem;
import com.example.classproject.domain.User;
import com.example.classproject.dto.CommentDtos.CommentRequest;
import com.example.classproject.dto.CommentDtos.CommentResponse;
import com.example.classproject.repository.CommentRepository;
import com.example.classproject.repository.LostItemRepository;
import com.example.classproject.repository.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentService {

    private final CommentRepository commentRepository;
    private final LostItemRepository lostItemRepository;
    private final UserRepository userRepository;

    public List<CommentResponse> findByLostItemId(Long lostItemId) {
        return commentRepository.findByLostItemIdOrderByCreatedAtAsc(lostItemId).stream()
                .map(CommentResponse::from)
                .toList();
    }

    @Transactional
    public CommentResponse create(Long lostItemId, CommentRequest request, String username) {
        LostItem lostItem = getLostItem(lostItemId);
        User author = getUser(username);
        Comment comment = Comment.create(request.content(), lostItem, author);
        return CommentResponse.from(commentRepository.save(comment));
    }

    @Transactional
    public void delete(Long commentId, String username) {
        User user = getUser(username);
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("댓글을 찾을 수 없습니다."));

        if (!comment.isWrittenBy(user)) {
            throw new AccessDeniedException("댓글 작성자만 삭제할 수 있습니다.");
        }

        commentRepository.delete(comment);
    }

    private LostItem getLostItem(Long lostItemId) {
        return lostItemRepository.findById(lostItemId)
                .orElseThrow(() -> new IllegalArgumentException("분실물 게시글을 찾을 수 없습니다."));
    }

    private User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));
    }
}
