package com.example.screenwriting.screenplay.entity;

import java.util.Date;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "screenplay_likes", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "screenplay_id"}))
public class Like {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "screenplay_id", nullable = false)
    private Screenplay screenplay;

    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt = new Date();

    // Constructors
    public Like() {}

    public Like(User user, Screenplay screenplay) {
        this.user = user;
        this.screenplay = screenplay;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Screenplay getScreenplay() { return screenplay; }
    public void setScreenplay(Screenplay screenplay) { this.screenplay = screenplay; }

    public Date getCreatedAt() { return createdAt; }
}

