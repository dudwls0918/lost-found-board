package com.example.classproject.service;

import com.example.classproject.domain.LostItem;
import com.example.classproject.domain.User;
import com.example.classproject.dto.LostItemDtos.LostItemRequest;
import com.example.classproject.dto.LostItemDtos.LostItemResponse;
import com.example.classproject.repository.CommentRepository;
import com.example.classproject.repository.LostItemRepository;
import com.example.classproject.repository.UserRepository;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LostItemService {

    private final LostItemRepository lostItemRepository;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;
    private final FileStorageService fileStorageService;

    public List<LostItemResponse> findAll() {
        return lostItemRepository.findAll().stream()
                .sorted(Comparator.comparing(LostItem::getCreatedAt).reversed())
                .map(LostItemResponse::from)
                .toList();
    }

    public LostItemResponse findById(Long id) {
        return LostItemResponse.from(getLostItem(id));
    }

    public List<LostItemResponse> findMine(String username) {
        return lostItemRepository.findByAuthorUsernameOrderByCreatedAtDesc(username).stream()
                .map(LostItemResponse::from)
                .toList();
    }

    @Transactional
    public LostItemResponse create(LostItemRequest request, String username, org.springframework.web.multipart.MultipartFile image) {
        User author = getUser(username);
        String imageUrl = fileStorageService.storeLostItemImage(image);
        LostItem item = LostItem.create(
                request.title(),
                request.category(),
                request.place(),
                request.eventDate(),
                request.contact(),
                request.status(),
                request.description(),
                imageUrl,
                author
        );
        return LostItemResponse.from(lostItemRepository.save(item));
    }

    @Transactional
    public LostItemResponse update(Long id, LostItemRequest request, String username, org.springframework.web.multipart.MultipartFile image) {
        User user = getUser(username);
        LostItem item = getLostItem(id);
        checkOwner(item, user);
        String imageUrl = fileStorageService.storeLostItemImage(image);
        String oldImageUrl = item.getImageUrl();
        item.update(
                request.title(),
                request.category(),
                request.place(),
                request.eventDate(),
                request.contact(),
                request.status(),
                request.description(),
                imageUrl == null ? item.getImageUrl() : imageUrl
        );
        if (imageUrl != null) {
            fileStorageService.deleteLostItemImage(oldImageUrl);
        }
        return LostItemResponse.from(item);
    }

    @Transactional
    public void delete(Long id, String username) {
        User user = getUser(username);
        LostItem item = getLostItem(id);
        checkOwner(item, user);
        commentRepository.deleteByLostItemId(id);
        lostItemRepository.delete(item);
        fileStorageService.deleteLostItemImage(item.getImageUrl());
    }

    private User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));
    }

    private LostItem getLostItem(Long id) {
        return lostItemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("분실물 게시글을 찾을 수 없습니다."));
    }

    private void checkOwner(LostItem item, User user) {
        if (!item.isWrittenBy(user)) {
            throw new AccessDeniedException("작성자만 수정 또는 삭제할 수 있습니다.");
        }
    }
}
