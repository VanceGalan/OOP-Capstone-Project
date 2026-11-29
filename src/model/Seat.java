package model;
// NO seatType, NO VIP, NO price — price comes from Screening.price
public class Seat {
    private String seatId;
    private String screeningId;
    private char rowLetter;
    private int seatNumber;
    private boolean isReserved;

    public Seat(){}

    public Seat(String seatId, String screeningId, char rowLetter, int seatNumber, boolean isReserved){
        this.seatId = seatId;
        this.screeningId = screeningId;
        this.rowLetter = rowLetter;
        this.seatNumber = seatNumber;
        this.isReserved = isReserved;
    }

    public boolean reserveSeat() { if (isReserved) return false; isReserved = true; return true; }
    public void releaseSeat() { isReserved = false; }

    public String getSeatLabel(){
        return String.valueOf(rowLetter) + seatNumber;
    }

    public String getSeatId() {
        return seatId;
    }

    public void setSeatId(String seatId) {
        this.seatId = seatId;
    }

    public String getScreeningId() {
        return screeningId;
    }

    public void setScreeningId(String screeningId) {
        this.screeningId = screeningId;
    }

    public char getRowLetter() {
        return rowLetter;
    }

    public void setRowLetter(char rowLetter) {
        this.rowLetter = rowLetter;
    }

    public int getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(int seatNumber) {
        this.seatNumber = seatNumber;
    }

    public boolean isReserved() {
        return isReserved;
    }

    public void setReserved(boolean reserved) {
        isReserved = reserved;
    }
}
