package com.example.recipeservice.domain;

import com.example.recipeservice.enums.DishCategory;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "dishes")
public class Dish {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String name;

    @ElementCollection
    @CollectionTable(name = "dish_photos", joinColumns = @JoinColumn(name = "dish_id"))
    @Column(name = "photo", columnDefinition = "TEXT", nullable = false)
    private List<String> photos = new ArrayList<>();

    @Column(nullable = false)
    private Double caloriesPerPortion;

    @Column(nullable = false)
    private Double proteinsPerPortion;

    @Column(nullable = false)
    private Double fatsPerPortion;

    @Column(nullable = false)
    private Double carbsPerPortion;

    @Column(nullable = false)
    private Double portionSize;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 64)
    private DishCategory category;

    @Column(nullable = false)
    private boolean vegan;

    @Column(nullable = false)
    private boolean noGluten;

    @Column(nullable = false)
    private boolean noSugar;

    @OneToMany(mappedBy = "dish", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DishIngredient> ingredients = new ArrayList<>();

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

    public Double getCaloriesPerPortion() {
        return caloriesPerPortion;
    }

    public void setCaloriesPerPortion(Double caloriesPerPortion) {
        this.caloriesPerPortion = caloriesPerPortion;
    }

    public Double getProteinsPerPortion() {
        return proteinsPerPortion;
    }

    public void setProteinsPerPortion(Double proteinsPerPortion) {
        this.proteinsPerPortion = proteinsPerPortion;
    }

    public Double getFatsPerPortion() {
        return fatsPerPortion;
    }

    public void setFatsPerPortion(Double fatsPerPortion) {
        this.fatsPerPortion = fatsPerPortion;
    }

    public Double getCarbsPerPortion() {
        return carbsPerPortion;
    }

    public void setCarbsPerPortion(Double carbsPerPortion) {
        this.carbsPerPortion = carbsPerPortion;
    }

    public Double getPortionSize() {
        return portionSize;
    }

    public void setPortionSize(Double portionSize) {
        this.portionSize = portionSize;
    }

    public DishCategory getCategory() {
        return category;
    }

    public void setCategory(DishCategory category) {
        this.category = category;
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

    public List<DishIngredient> getIngredients() {
        return ingredients;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}

