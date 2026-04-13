package models;

public class Movie {
    private int    movieId;
    private String title;
    private String genre;
    private int    duration;
    private String language;
    private String rating;
    private String description;

    public Movie() {}

    public Movie(int movieId, String title, String genre, int duration,
                 String language, String rating, String description) {
        this.movieId     = movieId;
        this.title       = title;
        this.genre       = genre;
        this.duration    = duration;
        this.language    = language;
        this.rating      = rating;
        this.description = description;
    }

    public int    getMovieId()     { return movieId; }
    public String getTitle()       { return title; }
    public String getGenre()       { return genre; }
    public int    getDuration()    { return duration; }
    public String getLanguage()    { return language; }
    public String getRating()      { return rating; }
    public String getDescription() { return description; }

    public void setMovieId(int id)           { this.movieId     = id; }
    public void setTitle(String title)       { this.title       = title; }
    public void setGenre(String genre)       { this.genre       = genre; }
    public void setDuration(int dur)         { this.duration    = dur; }
    public void setLanguage(String lang)     { this.language    = lang; }
    public void setRating(String r)          { this.rating      = r; }
    public void setDescription(String desc)  { this.description = desc; }

    @Override public String toString() { return title; }
}
