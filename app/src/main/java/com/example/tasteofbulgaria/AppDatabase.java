package com.example.tasteofbulgaria;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.tasteofbulgaria.dao.FavoriteRecipeDao;
import com.example.tasteofbulgaria.dao.PurchasedTicketDao;
import com.example.tasteofbulgaria.dao.TicketCartDao;
import com.example.tasteofbulgaria.entity.FavoriteRecipe;
import com.example.tasteofbulgaria.entity.PurchasedTicket;
import com.example.tasteofbulgaria.entity.TicketCartItem;

@Database(
        entities = {
                FavoriteRecipe.class,
                TicketCartItem.class,
                PurchasedTicket.class
        },
        version = 4,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    public abstract FavoriteRecipeDao favoriteRecipeDao();
    public abstract TicketCartDao ticketCartDao();
    public abstract PurchasedTicketDao purchasedTicketDao();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "taste_of_bulgaria_db"
                            )
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}