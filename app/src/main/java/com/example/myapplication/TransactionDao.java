package com.example.myapplication;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface TransactionDao {
    @Insert
    void insert(Transaction transaction);

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    List<Transaction> getAllTransactions();
    
    @Query("SELECT * FROM transactions WHERE originalMessage = :messageText LIMIT 1")
    Transaction getTransactionByMessage(String messageText);
}
