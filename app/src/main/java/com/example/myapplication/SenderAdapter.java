package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class SenderAdapter extends RecyclerView.Adapter<SenderAdapter.SenderViewHolder> {

    private List<SmsScanner.SmsSenderGroup> senderList;
    private List<String> selectedSenders = new ArrayList<>();

    public SenderAdapter(List<SmsScanner.SmsSenderGroup> senderList) {
        this.senderList = senderList;
    }

    @NonNull
    @Override
    public SenderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_sender, parent, false);
        return new SenderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SenderViewHolder holder, int position) {
        SmsScanner.SmsSenderGroup sender = senderList.get(position);
        holder.textViewSender.setText(sender.senderAddress);
        
        holder.checkBoxSender.setOnCheckedChangeListener(null);
        holder.checkBoxSender.setChecked(selectedSenders.contains(sender.senderAddress));

        holder.checkBoxSender.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                selectedSenders.add(sender.senderAddress);
            } else {
                selectedSenders.remove(sender.senderAddress);
            }
        });
    }

    @Override
    public int getItemCount() {
        return senderList.size();
    }

    public List<String> getSelectedSenders() {
        return selectedSenders;
    }

    static class SenderViewHolder extends RecyclerView.ViewHolder {
        CheckBox checkBoxSender;
        TextView textViewSender;

        public SenderViewHolder(@NonNull View itemView) {
            super(itemView);
            checkBoxSender = itemView.findViewById(R.id.checkBoxSender);
            textViewSender = itemView.findViewById(R.id.textViewSender);
        }
    }
}
