package com.example.lab1;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.credentials.ClearCredentialStateRequest;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.exceptions.ClearCredentialException;
import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import java.util.concurrent.Executors;

public class ProfileActivity extends AppCompatActivity {
    // Initialize variables
    private ImageView ivImage;
    private TextView tvName;
    private Button btLogout;
    private FirebaseAuth firebaseAuth;
    private CredentialManager credentialManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Assign variables
        ivImage = findViewById(R.id.iv_image);
        tvName = findViewById(R.id.tv_name);
        btLogout = findViewById(R.id.bt_logout);

        // Initialize Firebase Auth
        firebaseAuth = FirebaseAuth.getInstance();

        // Initialize Firebase user
        FirebaseUser firebaseUser = firebaseAuth.getCurrentUser();

        // Check condition
        if (firebaseUser != null) {
            // When Firebase user is not null, set image and name
            Glide.with(this).load(firebaseUser.getPhotoUrl()).into(ivImage);
            tvName.setText(firebaseUser.getDisplayName());
        }

        // Initialize Credential Manager
        credentialManager = CredentialManager.create(this);

        btLogout.setOnClickListener(view -> {
            // Sign out using Credential Manager
            btLogout.setEnabled(false);
            ClearCredentialStateRequest signOutRequest = new ClearCredentialStateRequest();
            credentialManager.clearCredentialStateAsync(
                signOutRequest,
                null,
                //Executors.newSingleThreadExecutor(),
                ContextCompat.getMainExecutor(this),
                new CredentialManagerCallback<Void, ClearCredentialException>() {
                    @Override
                    public void onResult(Void result) {
                        // Sign out from Firebase

                        firebaseAuth.signOut();
                        if (firebaseAuth.getCurrentUser() == null) {
                            runOnUiThread(() -> {
                                // Display Toast
                                Toast.makeText(getApplicationContext(), "Logout successful", Toast.LENGTH_SHORT).show();
                                // Finish activity
                                finish();
                            });
                        }
                    }

                    @Override
                    public void onError(@NonNull ClearCredentialException e) {
                        // Даже если очистка не удалась, Firebase-сессию нужно закрыть
                        firebaseAuth.signOut();
                        runOnUiThread(() -> {
                            Toast.makeText(getApplicationContext(), "Выход выполнен (с ошибкой очистки)", Toast.LENGTH_SHORT).show();
                            finish();
                        });
                    }
                });
            btLogout.setEnabled(false);
        });
    }
}
