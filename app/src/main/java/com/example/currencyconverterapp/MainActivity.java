package com.example.currencyconverterapp;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.annotations.SerializedName;
import java.util.HashMap;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.GET;

public class MainActivity extends AppCompatActivity {

    public static class ExchangeRatesResponse {
        @SerializedName("rates")
        public HashMap<String, Double> conversionRates;
    }

    public interface CurrencyApiService {
        @GET("api/v1/currencies/usd.json")
        Call<ExchangeRatesResponse> getLatestRates();
    }

    // Interactive Dashboard View Elements
    private EditText etFromAmount;
    private Spinner spinnerFrom, spinnerTo;
    private TextView tvToCalculated, tvMidMarketIndicator;
    private ImageView btnSwap;

    // 15 Currencies Matrix Target Elements
    private TextView matrixInr, matrixEur, matrixAed, matrixJpy, matrixGbp, matrixCny,
            matrixAud, matrixCad, matrixChf, matrixSar, matrixSgd, matrixNzd, matrixZar, matrixBrl;

    private HashMap<String, Double> globalRatesMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Phase 1: Full-Screen Rectangular Layout Init 📱
        setContentView(R.layout.activity_splash);

        // Phase 2: Asynchronous Delay Engine for 5 Seconds Switch
        new Handler(Looper.getMainLooper()).postDelayed(() -> {

            // Inflate Actual App Content Frame
            setContentView(R.layout.activity_main);

            // Dynamic XML UI Binding Realtime Target Blocks
            etFromAmount = findViewById(R.id.etFromAmount);
            spinnerFrom = findViewById(R.id.spinnerFrom);
            spinnerTo = findViewById(R.id.spinnerTo);
            tvToCalculated = findViewById(R.id.tvToCalculated);
            tvMidMarketIndicator = findViewById(R.id.tvMidMarketIndicator);
            btnSwap = findViewById(R.id.btnSwap);

            bindMatrixTextViews();

            // Setup Currencies Adapter Configuration Data Matrix
            String[] currencies = {"USD", "INR", "EUR", "AED", "JPY", "GBP", "CNY", "AUD", "CAD", "CHF", "SAR", "SGD", "NZD", "ZAR", "BRL"};
            ArrayAdapter<String> adapter = new ArrayAdapter<>(MainActivity.this, android.R.layout.simple_spinner_item, currencies);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerFrom.setAdapter(adapter);
            spinnerTo.setAdapter(adapter);
            spinnerTo.setSelection(1); // Default targets to INR Rupee Matrix

            initializeLogicListeners();
            fetchLiveMarketRates();

        }, 5000); // Strict 5-Second Delay Hold Rule Loop Window
    }

    private void initializeLogicListeners() {
        TextWatcher computationWatcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { runLiveTransformation(); }
            @Override public void afterTextChanged(Editable s) {}
        };
        etFromAmount.addTextChangedListener(computationWatcher);

        AdapterView.OnItemSelectedListener interactionListener = new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) { runLiveTransformation(); }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        };
        spinnerFrom.setOnItemSelectedListener(interactionListener);
        spinnerTo.setOnItemSelectedListener(interactionListener);

        btnSwap.setOnClickListener(v -> {
            int fromPos = spinnerFrom.getSelectedItemPosition();
            int toPos = spinnerTo.getSelectedItemPosition();
            spinnerFrom.setSelection(toPos);
            spinnerTo.setSelection(fromPos);
            runLiveTransformation();
        });
    }

    private void fetchLiveMarketRates() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://cdn.jsdelivr.net/gh/fawazahmed0/currency-api@1/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        CurrencyApiService service = retrofit.create(CurrencyApiService.class);
        service.getLatestRates().enqueue(new Callback<ExchangeRatesResponse>() {
            @Override
            public void onResponse(Call<ExchangeRatesResponse> call, Response<ExchangeRatesResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    globalRatesMap = response.body().conversionRates;
                    runOnUiThread(() -> {
                        tvMidMarketIndicator.setText("Live Cloud Exchange Rates Synchronized Successfully.");
                        populateDashboardMatrix();
                        runLiveTransformation();
                    });
                } else {
                    useOfflineFallback();
                }
            }

            @Override
            public void onFailure(Call<ExchangeRatesResponse> call, Throwable t) {
                useOfflineFallback();
            }
        });
    }

    private void useOfflineFallback() {
        globalRatesMap.put("USD", 1.0); globalRatesMap.put("INR", 83.50); globalRatesMap.put("EUR", 0.87);
        globalRatesMap.put("AED", 3.67); globalRatesMap.put("JPY", 161.36); globalRatesMap.put("GBP", 0.74);
        globalRatesMap.put("CNY", 7.27); globalRatesMap.put("AUD", 1.49); globalRatesMap.put("CAD", 1.36);
        globalRatesMap.put("CHF", 0.89); globalRatesMap.put("SAR", 3.75); globalRatesMap.put("SGD", 1.35);
        globalRatesMap.put("NZD", 1.63); globalRatesMap.put("ZAR", 18.20); globalRatesMap.put("BRL", 5.50);

        tvMidMarketIndicator.setText("Offline Mode: Stable Fallback Profile Active.");
        populateDashboardMatrix();
        runLiveTransformation();
    }

    private void populateDashboardMatrix() {
        matrixInr.setText(String.format(Locale.US, "₹ %.2f", globalRatesMap.get("INR")));
        matrixEur.setText(String.format(Locale.US, "€ %.4f", globalRatesMap.get("EUR")));
        matrixAed.setText(String.format(Locale.US, "د.إ %.2f", globalRatesMap.get("AED")));
        matrixJpy.setText(String.format(Locale.US, "¥ %.2f", globalRatesMap.get("JPY")));
        matrixGbp.setText(String.format(Locale.US, "£ %.4f", globalRatesMap.get("GBP")));
        matrixCny.setText(String.format(Locale.US, "¥ %.2f", globalRatesMap.get("CNY")));
        matrixAud.setText(String.format(Locale.US, "A$ %.2f", globalRatesMap.get("AUD")));
        matrixCad.setText(String.format(Locale.US, "C$ %.2f", globalRatesMap.get("CAD")));
        matrixChf.setText(String.format(Locale.US, "CHF %.2f", globalRatesMap.get("CHF")));
        matrixSar.setText(String.format(Locale.US, "ر.स %.2f", globalRatesMap.get("SAR")));
        matrixSgd.setText(String.format(Locale.US, "S$ %.2f", globalRatesMap.get("SGD")));
        matrixNzd.setText(String.format(Locale.US, "NZ$ %.2f", globalRatesMap.get("NZD")));
        matrixZar.setText(String.format(Locale.US, "R %.2f", globalRatesMap.get("ZAR")));
        matrixBrl.setText(String.format(Locale.US, "R$ %.2f", globalRatesMap.get("BRL")));
    }

    private void runLiveTransformation() {
        String inputStr = etFromAmount.getText().toString().trim();
        if (inputStr.isEmpty() || globalRatesMap.isEmpty()) {
            tvToCalculated.setText("0.00");
            return;
        }

        try {
            double amount = Double.parseDouble(inputStr);
            String from = spinnerFrom.getSelectedItem().toString();
            String to = spinnerTo.getSelectedItem().toString();

            double rateFrom = globalRatesMap.containsKey(from) ? globalRatesMap.get(from) : 1.0;
            double rateTo = globalRatesMap.containsKey(to) ? globalRatesMap.get(to) : 1.0;

            double result = (amount / rateFrom) * rateTo;
            tvToCalculated.setText(String.format(Locale.US, "%.2f", result));

        } catch (NumberFormatException e) {
            tvToCalculated.setText("0.00");
        }
    }

    private void bindMatrixTextViews() {
        matrixInr = findViewById(R.id.matrixInr); matrixEur = findViewById(R.id.matrixEur);
        matrixAed = findViewById(R.id.matrixAed); matrixJpy = findViewById(R.id.matrixJpy);
        matrixGbp = findViewById(R.id.matrixGbp); matrixCny = findViewById(R.id.matrixCny);
        matrixAud = findViewById(R.id.matrixAud); matrixCad = findViewById(R.id.matrixCad);
        matrixChf = findViewById(R.id.matrixChf); matrixSar = findViewById(R.id.matrixSar);
        matrixSgd = findViewById(R.id.matrixSgd); matrixNzd = findViewById(R.id.matrixNzd);
        matrixZar = findViewById(R.id.matrixZar); matrixBrl = findViewById(R.id.matrixBrl);
    }
}