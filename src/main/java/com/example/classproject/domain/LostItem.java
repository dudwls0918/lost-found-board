package com.example.classproject.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "lost_items")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LostItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 40)
    private String category;

    @Column(nullable = false, length = 150)
    private String place;

    @Column(nullable = false)
    private LocalDate eventDate;

    @Column(nullable = false, length = 100)
    private String contact;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private LostItemStatus status;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(length = 500)
    private String imageUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    private LostItem(
            String title,
            String category,
            String place,
            LocalDate eventDate,
            String contact,
            LostItemStatus status,
            String description,
            String imageUrl,
            User author
    ) {
        this.title = title;
        this.category = category;
        this.place = place;
        this.eventDate = eventDate;
        this.contact = contact;
        this.status = status;
        this.description = description;
        this.imageUrl = imageUrl;
        this.author = author;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    public static LostItem create(
            String title,
            String category,
            String place,
            LocalDate eventDate,
            String contact,
            LostItemStatus status,
            String description,
            String imageUrl,
            User author
    ) {
        return new LostItem(title, category, place, eventDate, contact, status, description, imageUrl, author);
    }

    public void update(
            String title,
            String category,
            String place,
            LocalDate eventDate,
            String contact,
            LostItemStatus status,
            String description,
            String imageUrl
    ) {
        this.title = title;
        this.category = category;
        this.place = place;
        this.eventDate = eventDate;
        this.contact = contact;
        this.status = status;
        this.description = description;
        this.imageUrl = imageUrl;
        this.updatedAt = LocalDateTime.now();
    }

    public boolean isWrittenBy(User user) {
        return author.getId().equals(user.getId());
    }
}
