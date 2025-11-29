package com.example.currencyrates;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements DataLoaderCallback {

    private static final String RATES_URL = "http://www.floatrates.com/daily/usd.xml";

    private EditText etFilter;
    private TextView txtStatus;

    private ArrayAdapter<CurrencyRate> adapter;
    private final List<CurrencyRate> fullList = new ArrayList<>();
    private final List<CurrencyRate> filteredList = new ArrayList<>();

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etFilter = findViewById(R.id.etFilter);
        Button btnFilter = findViewById(R.id.btnFilter);
        ListView listViewRates = findViewById(R.id.listViewRates);
        txtStatus = findViewById(R.id.txtStatus);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, filteredList);
        listViewRates.setAdapter(adapter);

        txtStatus.setText("Loading rates...");

        btnFilter.setOnClickListener(view -> applyFilter());

        loadCurrencyRates();
    }

    private void loadCurrencyRates() {
        DataLoader dataLoader = new DataLoader(this);
        dataLoader.execute(RATES_URL);
    }

    private void applyFilter() {
        String query = etFilter.getText().toString().trim().toLowerCase();

        filteredList.clear();

        if (query.isEmpty()) {
            filteredList.addAll(fullList);
        } else {
            for (CurrencyRate rate : fullList) {
                String code = rate.getCode() == null ? "" : rate.getCode().toLowerCase();
                String name = rate.getName() == null ? "" : rate.getName().toLowerCase();

                if (code.contains(query) || name.contains(query)) {
                    filteredList.add(rate);
                }
            }

            if (filteredList.isEmpty()) {
                Toast.makeText(this,
                        "No currency found for: " + query,
                        Toast.LENGTH_SHORT).show();
            }
        }

        adapter.notifyDataSetChanged();
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onDataLoaded(List<CurrencyRate> rates) {
        fullList.clear();
        fullList.addAll(rates);

        filteredList.clear();
        filteredList.addAll(rates);

        adapter.notifyDataSetChanged();

        txtStatus.setText("Loaded " + rates.size() + " currency rates.");
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onError(String errorMessage) {
        txtStatus.setText("Error: " + errorMessage);
        Toast.makeText(this,
                "Error loading rates: " + errorMessage,
                Toast.LENGTH_LONG).show();
    }
}
