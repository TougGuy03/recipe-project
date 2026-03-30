package com.example.recipeservice.domain;

import com.example.recipeservice.enums.CookingNeed;
import com.example.recipeservice.enums.ProductCategory;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String name;

    @ElementCollection
    @CollectionTable(name = "product_photos", joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "photo", columnDefinition = "TEXT", nullable = false)
    private List<String> photos = new ArrayList<>();

    @Column(nullable = false)
    private Double caloriesPer100g;

    @Column(nullable = false)
    private Double proteinsPer100g;

    @Column(nullable = false)
    private Double fatsPer100g;

    @Column(nullable = false)
    private Double carbsPer100g;

    @Column(length = 4000)
    private String compositionText;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 64)
    private ProductCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 64)
    private CookingNeed cookingNeed;

    @Column(nullable = false)
    private boolean vegan;

    @Column(nullable = false)
    private boolean noGluten;

    @Column(nullable = false)
    private boolean noSugar;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = true)
    private Instant updatedAt;

    @PrePersist
    void prePersist() {
        var now = Instant.now();
        this.createdAt = now;
        this.updatedAt = null;
    }

    @PreUpdate
    void preUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getPhotos() {
        return photos;
    }

    public void setPhotos(List<String> photos) {
        this.photos = photos == null ? new ArrayList<>() : photos;
    }

    public Double getCaloriesPer100g() {
        return caloriesPer100g;
    }

    public void setCaloriesPer100g(Double caloriesPer100g) {
        this.caloriesPer100g = caloriesPer100g;
    }

    public Double getProteinsPer100g() {
        return proteinsPer100g;
    }

    public void setProteinsPer100g(Double proteinsPer100g) {
        this.proteinsPer100g = proteinsPer100g;
    }

    public Double getFatsPer100g() {
        return fatsPer100g;
    }

    public void setFatsPer100g(Double fatsPer100g) {
        this.fatsPer100g = fatsPer100g;
    }

    public Double getCarbsPer100g() {
        return carbsPer100g;
    }

    public void setCarbsPer100g(Double carbsPer100g) {
        this.carbsPer100g = carbsPer100g;
    }

    public String getCompositionText() {
        return compositionText;
    }

    public void setCompositionText(String compositionText) {
        this.compositionText = compositionText;
    }

    public ProductCategory getCategory() {
        return category;
    }

    public void setCategory(ProductCategory category) {
        this.category = category;
    }

    public CookingNeed getCookingNeed() {
        return cookingNeed;
    }

    public void setCookingNeed(CookingNeed cookingNeed) {
        this.cookingNeed = cookingNeed;
    }

    public boolean isVegan() {
        return vegan;
    }

    public void setVegan(boolean vegan) {
        this.vegan = vegan;
    }

    public boolean isNoGluten() {
        return noGluten;
    }

    public void setNoGluten(boolean noGluten) {
        this.noGluten = noGluten;
    }

    public boolean isNoSugar() {
        return noSugar;
    }

    public void setNoSugar(boolean noSugar) {
        this.noSugar = noSugar;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}

