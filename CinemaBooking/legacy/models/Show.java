package models;

import java.sql.Date;

public class Show {
    private int    showId;
    private int    movieId;
    private String movieTitle;
    private Date   showDate;
    private String showTime;
    private String hall;
    private int    totalSeats;
    private double price;
    private int    availableSeats;

    public Show() {}

    public int    getShowId()        { return showId; }
    public int    getMovieId()       { return movieId; }
    public String getMovieTitle()    { return movieTitle; }
    public Date   getShowDate()      { return showDate; }
    public String getShowTime()      { return showTime; }
    public String getHall()          { return hall; }
    public int    getTotalSeats()    { return totalSeats; }
    public double getPrice()         { return price; }
    public int    getAvailableSeats(){ return availableSeats; }

    public void setShowId(int id)           { this.showId         = id; }
    public void setMovieId(int id)          { this.movieId        = id; }
    public void setMovieTitle(String t)     { this.movieTitle     = t; }
    public void setShowDate(Date d)         { this.showDate       = d; }
    public void setShowTime(String t)       { this.showTime       = t; }
    public void setHall(String hall)        { this.hall           = hall; }
    public void setTotalSeats(int s)        { this.totalSeats     = s; }
    public void setPrice(double p)          { this.price          = p; }
    public void setAvailableSeats(int a)    { this.availableSeats = a; }
}
