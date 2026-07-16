package com.example.myapplication;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.telephony.SmsMessage;
import android.util.Log;

import java.util.concurrent.Executors;

public class SmsReceiver extends BroadcastReceiver {

    private static final String TAG = "SmsReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent.getAction() != null && intent.getAction().equals("android.provider.Telephony.SMS_RECEIVED")) {
            Bundle bundle = intent.getExtras();
            if (bundle != null) {
                Object[] pdus = (Object[]) bundle.get("pdus");
                if (pdus == null) return;
                
                String format = bundle.getString("format");

                for (Object pdu : pdus) {
                    SmsMessage smsMessage = SmsMessage.createFromPdu((byte[]) pdu, format);
                    String sender = smsMessage.getDisplayOriginatingAddress();
                    String messageBody = smsMessage.getMessageBody();
                    long timestamp = smsMessage.getTimestampMillis();

                    Log.d(TAG, "SMS received from: " + sender);

                    // Note: In a full app, you might want to check if this sender is one of the "chosenSenders"
                    // saved in SharedPreferences. For now, we attempt to parse and if it matches keywords, we save it.

                    Transaction transaction = SmsParser.parseMessage(sender, messageBody, timestamp);
                    if (transaction != null) {
                        Executors.newSingleThreadExecutor().execute(() -> {
                            TransactionDao transactionDao = AppDatabase.getDatabase(context).transactionDao();
                            Transaction existing = transactionDao.getTransactionByMessage(messageBody);
                            if (existing == null) {
                                transactionDao.insert(transaction);
                                Log.d(TAG, "Transaction inserted: " + transaction.amount);
                            }
                        });
                    }
                }
            }
        }
    }
}
