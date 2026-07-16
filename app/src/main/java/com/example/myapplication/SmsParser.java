package com.example.myapplication;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SmsParser {

    // Regex to find amounts like NPR 82,000.00, Rs. 500, INR 500.00, Rs500 (requires currency prefix to avoid parsing account numbers)
    private static final String AMOUNT_REGEX = "(?i)(?:rs\\.?|inr|usd|npr)\\s*([0-9,]+(?:\\.[0-9]{1,2})?)";
    private static final Pattern amountPattern = Pattern.compile(AMOUNT_REGEX);

    public static Transaction parseMessage(String sender, String body, long timestamp) {
        String lowerBody = body.toLowerCase();

        boolean isWithdrawal = lowerBody.contains("withdrawn") || lowerBody.contains("withdraws")
                || lowerBody.contains("debited");
        boolean isDeposit = lowerBody.contains("deposited") || lowerBody.contains("credit")
                || lowerBody.contains("credited");

        if (!isWithdrawal && !isDeposit) {
            return null; // Not a relevant transaction message
        }

        String type = isWithdrawal ? "WITHDRAWAL" : "DEPOSIT";
        double amount = 0.0;

        Matcher matcher = amountPattern.matcher(body);
        if (matcher.find()) {
            try {
                String amountStr = matcher.group(1).replace(",", "");
                amount = Double.parseDouble(amountStr);
            } catch (NumberFormatException e) {
                // Keep amount as 0.0 if parsing fails
            }
        }

        if (amount > 0) {
            return new Transaction(sender, amount, type, timestamp, body);
        }

        return null;
    }
}
