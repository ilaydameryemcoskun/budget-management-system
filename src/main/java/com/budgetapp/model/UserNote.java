package com.budgetapp.model;

//İlayda Meryem Coşkun - 241201019

import jakarta.persistence.*;
import java.time.LocalDate;


@Entity
@Table(name = "user_notes")
public class UserNote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(length = 1000)
    private String content;

    private LocalDate createdDate;

    public UserNote() {}

    public UserNote(String title, String content) {
        this.title = title;
        this.content = content;
        this.createdDate = LocalDate.now();
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public LocalDate getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDate createdDate) { this.createdDate = createdDate; }
}
