package com.example.myapplication;

import android.app.Dialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    Button btn2sec;
    Button btn35sec;
    Button btnDialog;
    Button btnTest;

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

        btn2sec = findViewById(R.id.btn2sec);
        btn35sec = findViewById(R.id.btn35sec);
        btnDialog = findViewById(R.id.btnDialog);
        btnTest = findViewById(R.id.btnTest);

        String[] choices = {"Солнце", "Меркурий", "Луна", "Земля", "Марс"};
        boolean[] arr = {false, false, false, false, false};

        btn2sec.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast toast = Toast.makeText(MainActivity.this, "кнопка номер 1 нажата", Toast.LENGTH_SHORT);
                toast.show();
            }
        });

        btn35sec.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast toast = Toast.makeText(MainActivity.this, "кнопка номер 2 нажата", Toast.LENGTH_LONG);
                toast.show();
            }
        });

        btnDialog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this)
                        .setTitle("кнопка 3")
                        .setIcon(R.drawable.test_icon)
                        .setCancelable(false)
                        .setNegativeButton("Отмена", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                Toast toast = Toast.makeText(MainActivity.this, "Диалоговое окно закрыто", Toast.LENGTH_SHORT);
                                toast.show();
                            }
                        })
                        .setPositiveButton("Да", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                btn2sec.setBackgroundColor(Color.RED);
                                btn35sec.setBackgroundColor(Color.RED);
                                btnDialog.setBackgroundColor(Color.RED);
                                btnTest.setBackgroundColor(Color.RED);
                            }
                        });

                builder.show();
            }
        });

        btnTest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Выберите планеты")
                        .setCancelable(false)
                        .setMultiChoiceItems(choices, arr, new DialogInterface.OnMultiChoiceClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which, boolean isChecked) {
                                arr[which] = isChecked;
                            }
                        })
                        .setPositiveButton("Ок", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                if(arr[1] && arr[3] && arr[4] && !arr[0] && !arr[2]) {
                                    Toast toast = Toast.makeText(MainActivity.this, "Все верно!", Toast.LENGTH_SHORT);
                                    toast.show();
                                }
                                else {
                                    btnDialog.setVisibility(View.INVISIBLE);
                                    btnTest.setVisibility(View.INVISIBLE);
                                    btn2sec.setVisibility(View.INVISIBLE);
                                    btn35sec.setVisibility(View.INVISIBLE);
                                }
                            }
                        });
                builder.show();
            }
        });
    }
}