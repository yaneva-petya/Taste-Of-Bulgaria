package com.example.tasteofbulgaria.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "purchased_tickets")
public class PurchasedTicket {

    @PrimaryKey
    @NonNull
    private String purchasedTicketId;

    private String userId;
    private String eventId;
    private String eventTitle;
    private String city;
    private String venue;
    private long dateMillis;
    private int quantity;
    private double totalPrice;
    private long purchasedAt;
    private String imageUrl;

    public PurchasedTicket() {
    }

    @Ignore
    public PurchasedTicket(
            @NonNull String purchasedTicketId,
            String userId,
            String eventId,
            String eventTitle,
            String city,
            String venue,
            long dateMillis,
            int quantity,
            double totalPrice,
            long purchasedAt,
            String imageUrl
    ) {
        this.purchasedTicketId = purchasedTicketId;
        this.userId = userId;
        this.eventId = eventId;
        this.eventTitle = eventTitle;
        this.city = city;
        this.venue = venue;
        this.dateMillis = dateMillis;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.purchasedAt = purchasedAt;
        this.imageUrl = imageUrl;
    }

    @NonNull
    public String getPurchasedTicketId() {
        return purchasedTicketId;
    }

    public void setPurchasedTicketId(@NonNull String purchasedTicketId) {
        this.purchasedTicketId = purchasedTicketId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getEventTitle() {
        return eventTitle;
    }

    public void setEventTitle(String eventTitle) {
        this.eventTitle = eventTitle;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getVenue() {
        return venue;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public long getDateMillis() {
        return dateMillis;
    }

    public void setDateMillis(long dateMillis) {
        this.dateMillis = dateMillis;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public long getPurchasedAt() {
        return purchasedAt;
    }

    public void setPurchasedAt(long purchasedAt) {
        this.purchasedAt = purchasedAt;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}