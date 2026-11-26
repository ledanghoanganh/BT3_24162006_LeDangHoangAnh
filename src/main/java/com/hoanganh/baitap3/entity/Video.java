package com.hoanganh.baitap3.entity;

import java.io.Serializable;
import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "videos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = { "user", "category" })
public class Video implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "VideoId", length = 50)
    private String videoId;

    @Column(name = "Title", length = 500, nullable = false)
    private String title;

    @Column(name = "Description", length = 1000)
    private String description;

    @Column(name = "Poster", length = 500)
    private String poster;

    @Column(name = "VideoPath", length = 500)
    private String videoPath;

    @Column(name = "Views")
    private int views;

    @Column(name = "Active")
    private int active;

    @Column(name = "CreatedDate")
    @Builder.Default
    private Date createdDate = new Date();

    @ManyToOne
    @JoinColumn(name = "userId", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "CategoryId", nullable = true)
    private Category category;
}