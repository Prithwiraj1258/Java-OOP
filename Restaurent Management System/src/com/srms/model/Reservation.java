package com.srms.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Reservation implements Serializable {
    private static final long serialVersionUID = 1L;

    private String reservationId;
    private String customerName;
    private String customerPhone;
    private LocalDateTime dateTime;
    private String tableId;
    private boolean confirmed;

    public Reservation(String reservationId, String customerName, String customerPhone, LocalDateTime dateTime, String tableId) {
        this.reservationId = reservationId;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.dateTime = dateTime;
        this.tableId = tableId;
        this.confirmed = true;
    }

    public String getReservationId() {
        return reservationId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public String getTableId() {
        return tableId;
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public void confirmReservation() {
        this.confirmed = true;
    }

    public void cancelReservation() {
        this.confirmed = false;
    }

    @Override
    public String toString() {
        return "Reservation " + reservationId + ": " + customerName + " (" + customerPhone + ") at " + dateTime;
    }
}
