package com.example.lab1;

import android.graphics.Paint;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity {
    private LinearLayout llContainer;
    EditText mathScoreEV;
    EditText rusScoreEV;
    EditText informScoreEV;
    EditText socialScoreEV;
    EditText chemistryScoreEV;
    EditText physicsScoreEV;
    EditText engScoreEV;
    EditText geoScoreEV;
    Button confirmBtn;
    TextView resultTV;
    String API_URL = "https://nti.urfu.ru/ege-calc/json";
    List<String> result;
    OkHttpClient client = new OkHttpClient();
    Integer mathScore;
    Integer rusScore;
    Integer informScore;
    Integer socialScore;
    Integer chemistryScore;
    Integer physicsScore;
    Integer engScore;
    Integer geoScore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        llContainer = findViewById(R.id.llContainer);
        mathScoreEV = findViewById(R.id.mathScore);
        rusScoreEV = findViewById(R.id.rusScore);
        informScoreEV = findViewById(R.id.informScore);
        socialScoreEV = findViewById(R.id.socialScore);
        chemistryScoreEV = findViewById(R.id.chemistryScore);
        physicsScoreEV = findViewById(R.id.physicsScore);
        engScoreEV = findViewById(R.id.engScore);
        geoScoreEV = findViewById(R.id.geoScore);
        confirmBtn = findViewById(R.id.confirmBtn);
        resultTV = findViewById(R.id.resultTV);

        confirmBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mathScore = !mathScoreEV.getText().toString().isEmpty() ? Integer.parseInt(mathScoreEV.getText().toString()) : 0;
                rusScore = !rusScoreEV.getText().toString().isEmpty() ? Integer.parseInt(rusScoreEV.getText().toString()) : 0;
                informScore = !informScoreEV.getText().toString().isEmpty() ? Integer.parseInt(informScoreEV.getText().toString()) : 0;
                socialScore = !socialScoreEV.getText().toString().isEmpty() ? Integer.parseInt(socialScoreEV.getText().toString()) : 0;
                chemistryScore = !chemistryScoreEV.getText().toString().isEmpty() ? Integer.parseInt(chemistryScoreEV.getText().toString()) : 0;
                physicsScore = !physicsScoreEV.getText().toString().isEmpty() ? Integer.parseInt(physicsScoreEV.getText().toString()) : 0;
                engScore = !engScoreEV.getText().toString().isEmpty() ? Integer.parseInt(engScoreEV.getText().toString()) : 0;
                geoScore = !geoScoreEV.getText().toString().isEmpty() ? Integer.parseInt(geoScoreEV.getText().toString()) : 0;

                if (mathScoreEV.getText().toString().isEmpty() || rusScoreEV.getText().toString().isEmpty()) {
                    Toast toast = Toast.makeText(MainActivity.this, "Русский и математика обязательны к заполнению", Toast.LENGTH_SHORT);
                    toast.show();
                }
                else if (mathScore > 100 |
                        rusScore > 100 |
                        informScore > 100 |
                        socialScore > 100 |
                        chemistryScore > 100 |
                        physicsScore > 100 |
                        engScore > 100 |
                        geoScore > 100) {
                    Toast toast = Toast.makeText(MainActivity.this, "Проверьте правильность введенных данных", Toast.LENGTH_SHORT);
                    toast.show();
                }
                else {
                    llContainer.removeAllViews();
                    JSONObject jsonBody = new JSONObject();
                    try {
                        jsonBody.put("math", mathScore);
                        jsonBody.put("rus", rusScore);
                        jsonBody.put("inform", informScore);
                        jsonBody.put("social", socialScore);
                        jsonBody.put("chemistry", chemistryScore);
                        jsonBody.put("physics", physicsScore);
                        jsonBody.put("eng", engScore);
                        jsonBody.put("geo", geoScore);
                    } catch (JSONException e) {
                        Toast toast = Toast.makeText(MainActivity.this, e.getMessage(), Toast.LENGTH_SHORT);
                        toast.show();
                        return;
                    }

                    MediaType JSON = MediaType.parse("application/json; charset=utf-8");
                    RequestBody body = RequestBody.create(jsonBody.toString(), JSON);

                    Request request = new Request.Builder()
                            .url(API_URL)
                            .post(body)
                            .build();

                    client.newCall(request).enqueue(new Callback() {
                        @Override
                        public void onFailure(Call call, IOException e) {
                            runOnUiThread(() -> {
                                Toast toast = Toast.makeText(MainActivity.this, "Ошибка сети: " + e.getMessage(), Toast.LENGTH_LONG);
                                toast.show();
                            });
                        }

                        @Override
                        public void onResponse(Call call, Response response) throws IOException {
                            if (response.isSuccessful() && response.body() != null) {
                                String responseData = response.body().string();
                                try {
                                    JSONArray arr = new JSONArray(responseData);
                                    if (arr.length() > 0) {
                                        runOnUiThread(() -> {
                                            resultTV.setText("Ваши направления:");
                                        });
                                        for (Integer i = 0; i < arr.length(); i++) {
                                            JSONObject obj = arr.getJSONObject(i);
                                            runOnUiThread(() -> {
                                                addTextView("-" + obj.optString("specialty_name"));
                                            });
                                        }
                                    }
                                    else {
                                        runOnUiThread(() -> {
                                            resultTV.setText("Подходящих направлений не найдено :(");
                                        });
                                    }
                                } catch (JSONException e) {
                                    Toast toast = Toast.makeText(MainActivity.this, "Ошибка парсинга: " + e.getMessage(), Toast.LENGTH_LONG);
                                    toast.show();
                                }
                            } else {
                                Toast toast = Toast.makeText(MainActivity.this, "Ошибка сервера: " + response.code() + " " + response.message(), Toast.LENGTH_LONG);
                                toast.show();
                            }
                        }
                    });
                }
            }
        });
    }

    private void addTextView(String text) {
        TextView tv = new TextView(this);

        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 32);
        tv.setPaintFlags(tv.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        llContainer.addView(tv);
    }
}