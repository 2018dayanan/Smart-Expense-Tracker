package com.example.myapplication;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

    private List<Transaction> transactionList;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    public TransactionAdapter(List<Transaction> transactionList) {
        this.transactionList = transactionList;
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        Transaction txn = transactionList.get(position);
        holder.textTxnSender.setText(txn.sender);
        
        Date date = new Date(txn.timestamp);
        holder.textTxnDate.setText(dateFormat.format(date));

        if ("WITHDRAWAL".equals(txn.type)) {
            holder.textTxnAmount.setText("- " + txn.amount);
            holder.textTxnAmount.setTextColor(Color.parseColor("#F44336")); // Red
        } else {
            holder.textTxnAmount.setText("+ " + txn.amount);
            holder.textTxnAmount.setTextColor(Color.parseColor("#4CAF50")); // Green
        }
    }

    @Override
    public int getItemCount() {
        return transactionList != null ? transactionList.size() : 0;
    }

    public void updateData(List<Transaction> newData) {
        this.transactionList = newData;
        notifyDataSetChanged();
    }

    static class TransactionViewHolder extends RecyclerView.ViewHolder {
        TextView textTxnSender;
        TextView textTxnDate;
        TextView textTxnAmount;

        public TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            textTxnSender = itemView.findViewById(R.id.textTxnSender);
            textTxnDate = itemView.findViewById(R.id.textTxnDate);
            textTxnAmount = itemView.findViewById(R.id.textTxnAmount);
        }
    }
}
