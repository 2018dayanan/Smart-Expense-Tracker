package com.example.myapplication;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SmsScanner {

    public static class SmsSenderGroup {
        public String senderAddress;
        public int messageCount;

        public SmsSenderGroup(String senderAddress, int messageCount) {
            this.senderAddress = senderAddress;
            this.messageCount = messageCount;
        }
    }

    public static List<SmsSenderGroup> getUniqueSenders(Context context) {
        List<SmsSenderGroup> senderList = new ArrayList<>();
        Set<String> processedSenders = new HashSet<>();

        ContentResolver contentResolver = context.getContentResolver();
        Uri uri = Uri.parse("content://sms/inbox");

        String[] projection = new String[]{"address"};
        Cursor cursor = contentResolver.query(uri, projection, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int addressIndex = cursor.getColumnIndex("address");
                if (addressIndex != -1) {
                    String address = cursor.getString(addressIndex);

                    if (address != null && !processedSenders.contains(address)) {
                        processedSenders.add(address);
                        senderList.add(new SmsSenderGroup(address, 1));
                    }
                }
            } while (cursor.moveToNext());
            cursor.close();
        }
        return senderList;
    }

    public static void importSelectedInboxes(Context context, List<String> chosenSenders) {
        ContentResolver contentResolver = context.getContentResolver();
        Uri uri = Uri.parse("content://sms/inbox");
        TransactionDao transactionDao = AppDatabase.getDatabase(context).transactionDao();

        for (String sender : chosenSenders) {
            String selection = "address = ?";
            String[] selectionArgs = new String[]{sender};

            Cursor cursor = contentResolver.query(uri, new String[]{"body", "date"}, selection, selectionArgs, "date DESC");

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    int bodyIndex = cursor.getColumnIndex("body");
                    int dateIndex = cursor.getColumnIndex("date");

                    if (bodyIndex != -1 && dateIndex != -1) {
                        String body = cursor.getString(bodyIndex);
                        long timestamp = cursor.getLong(dateIndex);

                        Transaction transaction = SmsParser.parseMessage(sender, body, timestamp);
                        if (transaction != null) {
                            // Avoid duplicates
                            Transaction existing = transactionDao.getTransactionByMessage(body);
                            if (existing == null) {
                                transactionDao.insert(transaction);
                            }
                        }
                    }
                } while (cursor.moveToNext());
                cursor.close();
            }
        }
    }
}
