package com.example.myapplication;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;

public class DashboardActivity extends AppCompatActivity {

    private TextView textIncome, textExpense, textBalance;
    private RecyclerView recyclerViewTransactions;
    private TransactionAdapter adapter;
    private BarChart barChart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dashboard);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.dashboard_main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        textIncome = findViewById(R.id.textIncome);
        textExpense = findViewById(R.id.textExpense);
        textBalance = findViewById(R.id.textBalance);
        recyclerViewTransactions = findViewById(R.id.recyclerViewTransactions);
        barChart = findViewById(R.id.barChart);

        recyclerViewTransactions.setLayoutManager(new LinearLayoutManager(this));
        
        loadDashboardData();
    }

    private void loadDashboardData() {
        Executors.newSingleThreadExecutor().execute(() -> {
            TransactionDao dao = AppDatabase.getDatabase(this).transactionDao();
            List<Transaction> transactions = dao.getAllTransactions();

            Calendar currentCal = Calendar.getInstance();
            int currentMonth = currentCal.get(Calendar.MONTH);
            int currentYear = currentCal.get(Calendar.YEAR);

            double thisMonthIncome = 0;
            double thisMonthExpense = 0;

            // Maps to hold monthly totals (Key: Month Index 0-11)
            Map<Integer, Double> monthlyIncome = new HashMap<>();
            Map<Integer, Double> monthlyExpense = new HashMap<>();

            for (Transaction txn : transactions) {
                Calendar txnCal = Calendar.getInstance();
                txnCal.setTimeInMillis(txn.timestamp);
                int txnMonth = txnCal.get(Calendar.MONTH);
                int txnYear = txnCal.get(Calendar.YEAR);

                // Populate Graph Maps
                if ("DEPOSIT".equals(txn.type)) {
                    monthlyIncome.put(txnMonth, monthlyIncome.getOrDefault(txnMonth, 0.0) + txn.amount);
                    if (txnMonth == currentMonth && txnYear == currentYear) {
                        thisMonthIncome += txn.amount;
                    }
                } else if ("WITHDRAWAL".equals(txn.type)) {
                    monthlyExpense.put(txnMonth, monthlyExpense.getOrDefault(txnMonth, 0.0) + txn.amount);
                    if (txnMonth == currentMonth && txnYear == currentYear) {
                        thisMonthExpense += txn.amount;
                    }
                }
            }

            double finalThisMonthIncome = thisMonthIncome;
            double finalThisMonthExpense = thisMonthExpense;
            double finalBalance = finalThisMonthIncome - finalThisMonthExpense;

            runOnUiThread(() -> {
                // Set Top Summary
                textIncome.setText(String.format("%.2f", finalThisMonthIncome));
                textExpense.setText(String.format("%.2f", finalThisMonthExpense));
                textBalance.setText(String.format("%.2f", finalBalance));

                // Populate RecyclerView
                adapter = new TransactionAdapter(transactions);
                recyclerViewTransactions.setAdapter(adapter);

                // Setup BarChart
                setupBarChart(monthlyIncome, monthlyExpense);
            });
        });
    }

    private void setupBarChart(Map<Integer, Double> monthlyIncome, Map<Integer, Double> monthlyExpense) {
        ArrayList<BarEntry> incomeEntries = new ArrayList<>();
        ArrayList<BarEntry> expenseEntries = new ArrayList<>();
        
        String[] months = new String[]{"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

        for (int i = 0; i < 12; i++) {
            float income = monthlyIncome.getOrDefault(i, 0.0).floatValue();
            float expense = monthlyExpense.getOrDefault(i, 0.0).floatValue();
            
            incomeEntries.add(new BarEntry(i, income));
            expenseEntries.add(new BarEntry(i, expense));
        }

        BarDataSet incomeSet = new BarDataSet(incomeEntries, "Income");
        incomeSet.setColor(Color.parseColor("#4CAF50")); // Green
        
        BarDataSet expenseSet = new BarDataSet(expenseEntries, "Expense");
        expenseSet.setColor(Color.parseColor("#F44336")); // Red

        BarData data = new BarData(incomeSet, expenseSet);
        
        float groupSpace = 0.1f;
        float barSpace = 0.05f;
        float barWidth = 0.4f;

        data.setBarWidth(barWidth);
        
        barChart.setData(data);
        barChart.groupBars(0, groupSpace, barSpace);

        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(months));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setCenterAxisLabels(true);
        xAxis.setAxisMinimum(0f);
        xAxis.setAxisMaximum(12f);

        barChart.getDescription().setEnabled(false);
        barChart.animateY(1000);
        barChart.invalidate(); // refresh
    }
}
