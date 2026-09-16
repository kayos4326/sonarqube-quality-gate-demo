package com.mahidol.ict.booking;

/** A bookable campus event. */
public record Event(long id, String name, String venue, int capacity, int seatsTaken) {

    public int seatsLeft() {
        return capacity - seatsTaken;
    }

    public boolean isFull() {
        return seatsLeft() <= 0;
    }
}
