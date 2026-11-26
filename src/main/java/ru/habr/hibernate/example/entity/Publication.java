package ru.habr.hibernate.example.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.hibernate.annotations.Audited.Table;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Table(name = "publications")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Publication {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @EqualsAndHashCode.Include
    @Column(name = "title", length = 255, nullable = false)
    private String title;

    @EqualsAndHashCode.Include
    @Column(name = "published_at")
    private LocalDateTime publishedAt;
    @Column(name = "reading_time")
    private Integer readingTime;
    @Column(name = "views_count")
    private Integer viewsCount;
    @Column(name = "preview_text", columnDefinition = "TEXT")
    private String previewText;

    @OneToOne(mappedBy = "publication", cascade = CascadeType.ALL, orphanRemoval = true)
    private Info info;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private Author author;

    @ManyToMany
    @JoinTable(
        name = "publication_categories",
        joinColumns = @JoinColumn(name = "publication_id"),
        inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    private Set<Category> categories = new HashSet<>();

    @OneToMany(mappedBy = "publication", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Comment> comments = new ArrayList<>();

    public void setInfo(Info info) {
        this.info = info;
        if (info != null) {
            info.setPublication(this);
        }
    }

    public void addCategory(Category category) {
        if (category != null) {
            this.categories.add(category);
            category.getPublications().add(this);
        }
    }

    public void removeCategory(Category category) {
        if (category != null) {
            this.categories.remove(category);
            category.getPublications().remove(this);
        }
    }

    public void addComment(Comment comment) {
        comments.add(comment);
        comment.setPublication(this);
    }

    public void removeComment(Comment comment) {
        comments.remove(comment);
        comment.setPublication(null);
    }

}

