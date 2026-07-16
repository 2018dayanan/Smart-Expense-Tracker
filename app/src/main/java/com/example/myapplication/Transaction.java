package com.example.myapplication;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "transactions")
public class Transaction {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String sender;
    public double amount;
    public String type; // "WITHDRAWAL" or "DEPOSIT"
    public long timestamp;
    public String originalMessage;

    public Transaction(String sender, double amount, String type, long timestamp, String originalMessage) {
        this.sender = sender;
        this.amount = amount;
        this.type = type;
        this.timestamp = timestamp;
        this.originalMessage = originalMessage;
    }
}
