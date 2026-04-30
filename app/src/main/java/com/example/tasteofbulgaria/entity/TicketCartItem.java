package com.example.tasteofbulgaria.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "ticket_cart")
public class TicketCartItem {

    @PrimaryKey
    @NonNull
    private String cartItemId;

    private String userId;
    private String eventId;
    private String eventTitle;
    private String city;
    private String venue;
    private long dateMillis;
    private double pricePerTicket;
    private int quantity;
    private int availableTickets;
    private String imageUrl;

    public TicketCartItem() {
    }

    @Ignore
    public TicketCartItem(
            @NonNull String cartItemId,
            String userId,
            String eventId,
            String eventTitle,
            String city,
            String venue,
            long dateMillis,
            double pricePerTicket,
            int quantity,
            int availableTickets,
            String imageUrl
    ) {
        this.cartItemId = cartItemId;
        this.userId = userId;
        this.eventId = eventId;
        this.eventTitle = eventTitle;
        this.city = city;
        this.venue = venue;
        this.dateMillis = dateMillis;
        this.pricePerTicket = pricePerTicket;
        this.quantity = quantity;
        this.availableTickets = availableTickets;
        this.imageUrl = imageUrl;
    }

    @NonNull
    public String getCartItemId() {
        return cartItemId;
    }

    public void setCartItemId(@NonNull String cartItemId) {
        this.cartItemId = cartItemId;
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

    public double getPricePerTicket() {
        return pricePerTicket;
    }

    public void setPricePerTicket(double pricePerTicket) {
        this.pricePerTicket = pricePerTicket;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getAvailableTickets() {
        return availableTickets;
    }

    public void setAvailableTickets(int availableTickets) {
        this.availableTickets = availableTickets;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}