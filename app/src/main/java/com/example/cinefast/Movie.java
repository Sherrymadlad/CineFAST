package com.example.cinefast;

public class Movie {
    String posterLink;
    String name;
    String description;
    String trailerLink;
    Boolean isComing;

    public Boolean getComing() {
        return isComing;
    }

    public Movie(String posterLink, String name, String description, String trailerLink, Boolean isComing) {
        this.posterLink = posterLink;
        this.name = name;
        this.description = description;
        this.trailerLink = trailerLink;
        this.isComing = isComing;
    }

    public void setComing(Boolean coming) {
        isComing = coming;
    }

    public String getPosterLink() {
        return posterLink;
    }

    public void setPosterLink(String posterLink) {
        this.posterLink = posterLink;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTrailerLink() {
        return trailerLink;
    }

    public void setTrailerLink(String trailerLink) {
        this.trailerLink = trailerLink;
    }
}
