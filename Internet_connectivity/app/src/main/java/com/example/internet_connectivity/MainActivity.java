package com.example.internet_connectivity;

import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class MainActivity extends AppCompatActivity {

    EditText fname, myemail;
    Button bt;
    TextView result_textview;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        fname = findViewById(R.id.name_edit);
        myemail = findViewById(R.id.email_edit);
        bt = findViewById(R.id.btn_save);
        result_textview = findViewById(R.id.result_textview);

        bt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String name = fname.getText().toString().trim();
                String email = myemail.getText().toString().trim();

                if (name.isEmpty() || email.isEmpty()) {
                    result_textview.setText("Please enter both name and email.");
                    return;
                }

                new PostDataTask().execute("register", name, email);
            }
        });
    }

    private class PostDataTask extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... params) {

            String url_register =
                    "https://abajifartech.com/mad/insert_data.php";

            String operation = params[0];
            String name = params[1];
            String email = params[2];

            if (operation.equals("register")) {

                HttpURLConnection connection = null;

                try {

                    URL url = new URL(url_register);

                    connection = (HttpURLConnection) url.openConnection();

                    connection.setRequestMethod("POST");
                    connection.setDoOutput(true);
                    connection.setConnectTimeout(15000);
                    connection.setReadTimeout(15000);

                    connection.setRequestProperty(
                            "Content-Type",
                            "application/x-www-form-urlencoded"
                    );

                    String postData =
                            "name=" + URLEncoder.encode(name, "UTF-8") +
                                    "&email=" + URLEncoder.encode(email, "UTF-8");

                    OutputStream outputStream = connection.getOutputStream();

                    outputStream.write(postData.getBytes("UTF-8"));
                    outputStream.flush();
                    outputStream.close();

                    int responseCode = connection.getResponseCode();

                    BufferedReader reader;

                    if (responseCode >= 200 && responseCode < 300) {
                        reader = new BufferedReader(
                                new InputStreamReader(connection.getInputStream())
                        );
                    } else {
                        reader = new BufferedReader(
                                new InputStreamReader(connection.getErrorStream())
                        );
                    }

                    StringBuilder response = new StringBuilder();
                    String line;

                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }

                    reader.close();

                    return response.toString();

                } catch (Exception e) {

                    return "Error: " + e.getMessage();

                } finally {

                    if (connection != null) {
                        connection.disconnect();
                    }
                }
            }

            return null;
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);

            if (result != null) {
                result_textview.setText(result);
            } else {
                result_textview.setText("Failed to get server response.");
            }
        }
    }
}