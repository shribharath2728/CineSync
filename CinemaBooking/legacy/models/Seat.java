package models;

public class Seat {
    private int     seatId;
    private int     showId;
    private String  seatNumber;
    private boolean isBooked;

    public Seat() {}

    public Seat(int seatId, int showId, String seatNumber, boolean isBooked) {
        this.seatId     = seatId;
        this.showId     = showId;
        this.seatNumber = seatNumber;
        this.isBooked   = isBooked;
    }

    public int     getSeatId()     { return seatId; }
    public int     getShowId()     { return showId; }
    public String  getSeatNumber() { return seatNumber; }
    public boolean isBooked()      { return isBooked; }

    public void setSeatId(int id)         { this.seatId     = id; }
    public void setShowId(int id)         { this.showId     = id; }
    public void setSeatNumber(String s)   { this.seatNumber = s; }
    public void setBooked(boolean booked) { this.isBooked   = booked; }
}
