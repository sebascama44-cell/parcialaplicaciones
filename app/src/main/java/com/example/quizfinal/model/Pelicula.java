package com.example.quizfinal.model;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

// Serializable permite pasar el objeto completo de una pantalla a otra con un Intent
public class Pelicula implements Serializable {

    private String id;
    private String title;

    @SerializedName("original_title")
    private String originalTitle;

    private String image;        // póster vertical

    @SerializedName("movie_banner")
    private String movieBanner;  // imagen horizontal

    private String description;
    private String director;
    private String producer;

    @SerializedName("release_date")
    private String releaseDate;

    @SerializedName("running_time")
    private String runningTime;

    @SerializedName("rt_score")
    private String rtScore;

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getOriginalTitle() { return originalTitle; }
    public String getImage() { return image; }
    public String getMovieBanner() { return movieBanner; }
    public String getDescription() { return description; }
    public String getDirector() { return director; }
    public String getProducer() { return producer; }
    public String getReleaseDate() { return releaseDate; }
    public String getRunningTime() { return runningTime; }
    public String getRtScore() { return rtScore; }
}