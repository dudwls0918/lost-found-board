package com.example.classproject.dto;

import com.example.classproject.domain.LostItem;
import com.example.classproject.domain.LostItemStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class LostItemDtos {

    public record LostItemRequest(
            @NotBlank String title,
            @NotBlank String category,
            @NotBlank String place,
            @NotNull LocalDate eventDate,
            @NotBlank String contact,
            @NotNull LostItemStatus status,
            @NotBlank String description
    ) {
    }

    public record LostItemResponse(
            Long id,
            String title,
            String category,
            String place,
            LocalDate eventDate,
            String contact,
            LostItemStatus status,
            String description,
            String imageUrl,
            Long authorId,
            String authorNickname,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        public static LostItemResponse from(LostItem item) {
            return new LostItemResponse(
                    item.getId(),
                    item.getTitle(),
                    item.getCategory(),
                    item.getPlace(),
                    item.getEventDate(),
                    item.getContact(),
                    item.getStatus(),
                    item.getDescription(),
                    item.getImageUrl(),
                    item.getAuthor().getId(),
                    item.getAuthor().getNickname(),
                    item.getCreatedAt(),
                    item.getUpdatedAt()
            );
        }
    }
}
