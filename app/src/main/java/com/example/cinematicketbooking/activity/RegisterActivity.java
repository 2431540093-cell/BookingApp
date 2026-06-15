package com.example.cinematicketbooking.activity;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cinematicketbooking.R;
import com.example.cinematicketbooking.database.DatabaseHelper;

public class RegisterActivity extends AppCompatActivity {

    private EditText etRegEmail, etRegPassword, etRegConfirmPassword, etRegName, etRegPhone;
    private Button btnRegister, btnTabLogin, btnTabRegister;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = DatabaseHelper.getInstance(this);

        etRegEmail = findViewById(R.id.etRegEmail);
        etRegPassword = findViewById(R.id.etRegPassword);
        etRegConfirmPassword = findViewById(R.id.etRegConfirmPassword);
        etRegName = findViewById(R.id.etRegName);
        etRegPhone = findViewById(R.id.etRegPhone);
        btnRegister = findViewById(R.id.btnRegister);
        btnTabLogin = findViewById(R.id.btnTabLogin);
        btnTabRegister = findViewById(R.id.btnTabRegister);

        // Tab chuyển sang Đăng Nhập (quay lại)
        btnTabLogin.setOnClickListener(v -> finish());

        btnRegister.setOnClickListener(v -> handleRegister());
    }

    private void handleRegister() {
        String email = etRegEmail.getText().toString().trim();
        String password = etRegPassword.getText().toString().trim();
        String confirmPassword = etRegConfirmPassword.getText().toString().trim();
        String name = etRegName.getText().toString().trim();
        String phone = etRegPhone.getText().toString().trim();

        // Validate
        if (TextUtils.isEmpty(name)) {
            etRegName.setError("Vui lòng nhập họ tên");
            etRegName.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(email)) {
            etRegEmail.setError("Vui lòng nhập email");
            etRegEmail.requestFocus();
            return;
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etRegEmail.setError("Email không hợp lệ");
            etRegEmail.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(password) || password.length() < 6) {
            etRegPassword.setError("Mật khẩu tối thiểu 6 ký tự");
            etRegPassword.requestFocus();
            return;
        }
        if (!password.equals(confirmPassword)) {
            etRegConfirmPassword.setError("Mật khẩu xác nhận không khớp");
            etRegConfirmPassword.requestFocus();
            return;
        }

        // Kiểm tra email đã tồn tại chưa
        if (dbHelper.isEmailExists(email)) {
            etRegEmail.setError("Email này đã được đăng ký");
            etRegEmail.requestFocus();
            return;
        }

        // Lưu vào database
        boolean success = dbHelper.registerUser(email, password, name, phone);
        if (success) {
            Toast.makeText(this, "Đăng ký thành công! Vui lòng đăng nhập.", Toast.LENGTH_LONG).show();
            finish(); // Quay lại màn đăng nhập
        } else {
            Toast.makeText(this, "Đăng ký thất bại, thử lại.", Toast.LENGTH_SHORT).show();
        }
    }
}