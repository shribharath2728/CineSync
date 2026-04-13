package models;

import java.sql.Timestamp;

public class Booking {
    private int       bookingId;
    private int       userId;
    private String    username;
    private int       showId;
    private String    movieTitle;
    private String    showDate;
    private String    showTime;
    private String    hall;
    private String    seatNumbers;
    private double    totalPrice;
    private Timestamp bookedAt;
    private String    status;

    public Booking() {}

    public int       getBookingId()   { return bookingId; }
    public int       getUserId()      { return userId; }
    public String    getUsername()    { return username; }
    public int       getShowId()      { return showId; }
    public String    getMovieTitle()  { return movieTitle; }
    public String    getShowDate()    { return showDate; }
    public String    getShowTime()    { return showTime; }
    public String    getHall()        { return hall; }
    public String    getSeatNumbers() { return seatNumbers; }
    public double    getTotalPrice()  { return totalPrice; }
    public Timestamp getBookedAt()    { return bookedAt; }
    public String    getStatus()      { return status; }

    public void setBookingId(int id)          { this.bookingId   = id; }
    public void setUserId(int id)             { this.userId      = id; }
    public void setUsername(String u)         { this.username    = u; }
    public void setShowId(int id)             { this.showId      = id; }
    public void setMovieTitle(String t)       { this.movieTitle  = t; }
    public void setShowDate(String d)         { this.showDate    = d; }
    public void setShowTime(String t)         { this.showTime    = t; }
    public void setHall(String h)             { this.hall        = h; }
    public void setSeatNumbers(String s)      { this.seatNumbers = s; }
    public void setTotalPrice(double p)       { this.totalPrice  = p; }
    public void setBookedAt(Timestamp t)      { this.bookedAt    = t; }
    public void setStatus(String status)      { this.status      = status; }
}
