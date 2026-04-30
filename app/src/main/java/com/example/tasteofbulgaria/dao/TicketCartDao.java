package com.example.tasteofbulgaria.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.tasteofbulgaria.entity.TicketCartItem;

import java.util.List;

@Dao
public interface TicketCartDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(TicketCartItem item);

    @Update
    void update(TicketCartItem item);

    @Query("SELECT * FROM ticket_cart WHERE userId = :userId ORDER BY eventTitle ASC")
    List<TicketCartItem> getCartItemsByUser(String userId);

    @Query("SELECT * FROM ticket_cart WHERE userId = :userId AND eventId = :eventId LIMIT 1")
    TicketCartItem getByUserAndEventId(String userId, String eventId);

    @Query("DELETE FROM ticket_cart WHERE userId = :userId AND eventId = :eventId")
    void deleteByUserAndEventId(String userId, String eventId);

    @Query("DELETE FROM ticket_cart WHERE userId = :userId")
    void clearCartByUser(String userId);
}