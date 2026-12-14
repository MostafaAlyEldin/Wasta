package com.example.wasta.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "favors")
public class Favor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 2000)
    private String description;

    private int reward;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FavorStatus status;

    private LocalDateTime createdAt;

    @ManyToOne(optional = false)
    @JoinColumn(name = "poster_id")
    private User poster;

    @ManyToOne
    @JoinColumn(name = "helper_id")
    private User helper;

    public Favor() {
    }

    public Favor(String title, String description, int reward, User poster) {
        this.title = title;
        this.description = description;
        this.reward = reward;
        this.poster = poster;
        this.status = FavorStatus.OPEN;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getReward() { return reward; }
    public void setReward(int reward) { this.reward = reward; }

    public FavorStatus getStatus() { return status; }
    public void setStatus(FavorStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public User getPoster() { return poster; }
    public void setPoster(User poster) { this.poster = poster; }

    public User getHelper() { return helper; }
    public void setHelper(User helper) { this.helper = helper; }
}
