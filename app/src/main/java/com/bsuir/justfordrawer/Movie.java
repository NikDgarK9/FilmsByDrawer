package com.bsuir.justfordrawer;

public class Movie {
    private String MovieID,title,year,rating,genres,countries,description,imageUrl;
    private boolean isFavorite,isWatched,isWillWatch;

    public Movie(){
        //empty constructor
    }

    public Movie(String MovieID,String title, String year, String rating, String genres,String countries, String description, String imageUrl, boolean isFavorite, boolean isWatched, boolean isWillWatched) {
        this.MovieID = MovieID;
        this.title = title;
        this.year = year;
        this.rating = rating;
        this.genres = genres;
        this.countries=countries;
        this.description = description;
        this.imageUrl = imageUrl;
        this.isFavorite=isFavorite;
        this.isWatched = isWatched;
        this.isWillWatch = isWillWatched;
    }
    public String getMovieID() {
        return MovieID;
    }
    public String getTitle() {
        return title;
    }

    public String getYear() {
        return year;
    }

    public String getRating() {
        return rating;
    }

    public String getGenres() {
        return genres;
    }
    public String getCountries(){return countries;}

    public String getDescription() {
        return description;
    }

    public String getImageUrl() {
        return imageUrl;
    }
    public boolean isFavorite() {return isFavorite;}

    public boolean isWatched() {return isWatched;}

    public boolean isWillWatch() {return isWillWatch;}

    public void setMovieID(String movieID) {
        this.MovieID = movieID;
    }

}
