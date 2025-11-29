package com.example.currencyrates;

import android.os.AsyncTask;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

public class DataLoader extends AsyncTask<String, Void, List<CurrencyRate>> {

    private final DataLoaderCallback callback;
    private String errorMessage;

    public DataLoader(DataLoaderCallback callback) {
        this.callback = callback;
    }

    @Override
    protected List<CurrencyRate> doInBackground(String... params) {
        if (params == null || params.length == 0) {
            errorMessage = "No URL provided.";
            return null;
        }

        String urlString = params[0];

        HttpURLConnection connection = null;
        BufferedReader reader = null;

        try {
            URL url = new URL(urlString);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);
            connection.connect();

            int statusCode = connection.getResponseCode();
            if (statusCode != HttpURLConnection.HTTP_OK) {
                errorMessage = "HTTP error: " + statusCode;
                return null;
            }

            InputStream inputStream = connection.getInputStream();
            StringBuilder builder = new StringBuilder();

            reader = new BufferedReader(new InputStreamReader(inputStream));
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }

            String xmlData = builder.toString();

            return Parser.parseCurrencyRates(xmlData);

        } catch (Exception e) {
            errorMessage = e.getMessage();
            return null;

        } finally {
            if (connection != null) {
                connection.disconnect();
            }
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    @Override
    protected void onPostExecute(List<CurrencyRate> currencyRates) {
        if (callback == null) {
            return;
        }

        if (currencyRates != null) {
            callback.onDataLoaded(currencyRates);
        } else {
            if (errorMessage == null || errorMessage.isEmpty()) {
                errorMessage = "Unknown error while loading data.";
            }
            callback.onError(errorMessage);
        }
    }
}

interface DataLoaderCallback {
    void onDataLoaded(List<CurrencyRate> rates);
    void onError(String errorMessage);
}
