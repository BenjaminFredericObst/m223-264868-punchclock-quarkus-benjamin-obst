package ch.zli.m223.model;

import jakarta.persistence.*;

import java.util.LinkedList;
import java.util.List;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(readOnly = true)
    Long id;

    @Column(nullable = false)
    String title;


    @OneToMany(mappedBy = "category")
    @JsonIgnore
    private List<Entry> entries = new LinkedList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

}