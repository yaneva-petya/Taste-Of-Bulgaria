package com.example.tasteofbulgaria.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.tasteofbulgaria.entity.PurchasedTicket;

import java.util.List;

@Dao
public interface PurchasedTicketDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(PurchasedTicket item);

    @Query("SELECT * FROM purchased_tickets WHERE userId = :userId ORDER BY purchasedAt DESC")
    List<PurchasedTicket> getPurchasedTicketsByUser(String userId);
}