package com.perfume.ecom.payload;

import lombok.Data;

@Data
public class AIProductDetailsResponse {
    private String brand;
    private String category;
    private String season;
    private String timeOfDay;
    private String fragranceType;
    private String scentTop;
    private String scentHeart;
    private String scentBase;
    private String description;
    private String mainAccords;
    private String longevity;
    private String sillage;
    private String bestOccasions;
    private String whyYouLoveIt;
    private String tags;
}
