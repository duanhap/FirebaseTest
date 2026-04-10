package com.example.firebasetest;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.messaging.FirebaseMessaging;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private TextInputEditText editEmail, editPassword;
    private FirebaseAuth mAuth;

    private final ActivityResultLauncher<String> notifPermLauncher = registerForActivityResult(
        new ActivityResultContracts.RequestPermission(), granted ->
            Log.d(TAG, "Notification permission: " + (granted ? "granted" : "denied"))
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();

        if (mAuth.getCurrentUser() != null) {
            fetchAndSaveFcmToken();
            goToMovies();
            return;
        }

        editEmail = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);
        MaterialButton btnLogin = findViewById(R.id.btnLogin);
        MaterialButton btnRegister = findViewById(R.id.btnRegister);

        btnLogin.setOnClickListener(v -> {
            String email = getEmail();
            String password = getPassword();
            if (validate(email, password)) loginUser(email, password);
        });

        btnRegister.setOnClickListener(v -> {
            String email = getEmail();
            String password = getPassword();
            if (validate(email, password)) registerUser(email, password);
        });
    }

    private String getEmail() {
        return editEmail.getText() != null ? editEmail.getText().toString().trim() : "";
    }

    private String getPassword() {
        return editPassword.getText() != null ? editPassword.getText().toString().trim() : "";
    }

    private boolean validate(String email, String password) {
        if (TextUtils.isEmpty(email)) {
            editEmail.setError("Nhập email");
            editEmail.requestFocus();
            return false;
        }
        if (TextUtils.isEmpty(password)) {
            editPassword.setError("Nhập mật khẩu");
            editPassword.requestFocus();
            return false;
        }
        if (password.length() < 6) {
            editPassword.setError("Mật khẩu phải từ 6 ký tự");
            editPassword.requestFocus();
            return false;
        }
        return true;
    }

    private void loginUser(String email, String password) {
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        requestNotificationPermission();
                        fetchAndSaveFcmToken();
                        goToMovies();
                    } else {
                        Toast.makeText(this, "Sai email hoặc mật khẩu", Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void registerUser(String email, String password) {
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        requestNotificationPermission();
                        fetchAndSaveFcmToken();
                        Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
                        goToMovies();
                    } else {
                        String msg = task.getException() != null ? task.getException().getMessage() : "Lỗi không xác định";
                        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                    }
                });
    }

    /** Xin quyền POST_NOTIFICATIONS trên Android 13+ */
    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }

    /** Lấy FCM token và lưu lên Firestore */
    private void fetchAndSaveFcmToken() {
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                String token = task.getResult();
                Log.d(TAG, "FCM Token: " + token);
                MyFirebaseMessagingService.saveTokenToFirestore(token);
            } else {
                Log.w(TAG, "Lấy FCM token thất bại", task.getException());
            }
        });
    }

    private void goToMovies() {
        startActivity(new Intent(this, MovieActivity.class));
        finish();
    }
}
