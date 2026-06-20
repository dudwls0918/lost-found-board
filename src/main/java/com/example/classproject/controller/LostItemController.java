package com.example.classproject.controller;

import com.example.classproject.dto.LostItemDtos.LostItemRequest;
import com.example.classproject.dto.LostItemDtos.LostItemResponse;
import com.example.classproject.service.LostItemService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/lost-items")
@RequiredArgsConstructor
public class LostItemController {

    private final LostItemService lostItemService;

    @GetMapping
    public List<LostItemResponse> findAll() {
        return lostItemService.findAll();
    }

    @GetMapping("/{id}")
    public LostItemResponse findById(@PathVariable Long id) {
        return lostItemService.findById(id);
    }

    @GetMapping("/me")
    public List<LostItemResponse> findMine(Principal principal) {
        return lostItemService.findMine(principal.getName());
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public LostItemResponse create(
            @Valid @RequestPart("request") LostItemRequest request,
            @RequestPart(value = "image", required = false) MultipartFile image,
            Principal principal
    ) {
        return lostItemService.create(request, principal.getName(), image);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public LostItemResponse update(
            @PathVariable Long id,
            @Valid @RequestPart("request") LostItemRequest request,
            @RequestPart(value = "image", required = false) MultipartFile image,
            Principal principal
    ) {
        return lostItemService.update(id, request, principal.getName(), image);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, Principal principal) {
        lostItemService.delete(id, principal.getName());
    }
}
