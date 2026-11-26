package ru.habr.hibernate.example.entity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.Audited.Table;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "authors")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Author {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @EqualsAndHashCode.Include
    @Column(name = "nickname", length = 64, nullable = false)
    private String nickname;
    @Column(name = "name", length = 128)
    private String name;
    @Column(name = "rating", precision = 10, scale = 2)
    private BigDecimal rating;
    @Column(name = "followers_count")
    private Integer followersCount;

    @OneToMany(mappedBy = "author", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Publication> publications = new ArrayList<>();

    public void addPublication(Publication publication) {
        if (publication != null) {
            this.publications.add(publication);
            publication.setAuthor(this);
        }
    }

     public void removePublication(Publication publication) {
        if (publication != null) {
            this.publications.remove(publication);
            publication.setAuthor(null);
        }
    }
}