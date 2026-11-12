package com.example.lab1;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.HashMap;

public class MainActivity extends AppCompatActivity {

    private ListView listView;
    private DBHelper helper;
    private SQLiteDatabase database;
    private Button btnFood;
    private Button btnClothes;
    private Button btnToys;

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

        listView = findViewById(R.id.listView);
        btnFood = findViewById(R.id.btnFood);
        btnClothes = findViewById(R.id.btnClothes);
        btnToys = findViewById(R.id.btnToys);

        helper = new DBHelper(this);
        try {
            database = helper.getWritableDatabase();
        } catch(Exception e) {
            e.printStackTrace();
        }
//        Fill(1);

        btnFood.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Fill(1);
            }
        });

        btnClothes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Fill(2);
            }
        });

        btnToys.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Fill(3);
            }
        });
    }
    private void Fill(int id) {
        ArrayList<HashMap<String, String>> products = new ArrayList<>();
        HashMap<String, String> product;

        Cursor cursor = database.rawQuery("SELECT name, description, price || ' руб.' FROM products WHERE category_id = ?", new String[]{String.valueOf(id)});
        cursor.moveToFirst(); 

        while (!cursor.isAfterLast()) {
            product = new HashMap<>();
            // 3. Добавляем все три колонки.
            // Индексы 0, 1, 2 — это порядок колонок в вашем SQL-запросе (SELECT ...)
            product.put("name", cursor.getString(0));        // Название
            product.put("description", cursor.getString(1)); // Описание
            product.put("price", cursor.getString(2));       // Цена

            products.add(product);
            cursor.moveToNext();
        }
        cursor.close();

        SimpleAdapter adapter = new SimpleAdapter(
                this,
                products,
                R.layout.listview_item,
                new String[]{"name", "description", "price"},
                new int[]{R.id.textName, R.id.textDescription, R.id.textPrice}
        );
        listView.setAdapter(adapter);
    }
}