package com.example.classproject.controller;

import com.example.classproject.dto.CommentDtos.CommentRequest;
import com.example.classproject.dto.CommentDtos.CommentResponse;
import com.example.classproject.service.CommentService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/lost-items/{lostItemId}/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @GetMapping
    public List<CommentResponse> findByLostItemId(@PathVariable Long lostItemId) {
        return commentService.findByLostItemId(lostItemId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse create(
            @PathVariable Long lostItemId,
            @Valid @RequestBody CommentRequest request,
            Principal principal
    ) {
        return commentService.create(lostItemId, request, principal.getName());
    }

    @DeleteMapping("/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long commentId, Principal principal) {
        commentService.delete(commentId, principal.getName());
    }
}
