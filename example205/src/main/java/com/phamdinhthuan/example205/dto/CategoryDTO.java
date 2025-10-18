package com.phamdinhthuan.example205.dto;

public class CategoryDTO {
    private Integer id;
    private String name;

    // Constructors
    public CategoryDTO() {}
    public CategoryDTO(Integer id, String name) {
        this.id = id;
        this.name = name;
    }

    // Getters & Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
