package com.example.beatysalon;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.beatysalon.ui.LoginViewModel;

public class LoginActivity extends AppCompatActivity {

    // Пароль мастера. Поменяйте на свой
    private static final String ADMIN_PASSWORD = BuildConfig.ADMIN_PASSWORD;

    private LoginViewModel model;
    private EditText editName;
    private EditText editPhone;
    private EditText editPassword;
    private Button buttonClient;
    private Button buttonAdmin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        model = new ViewModelProvider(this).get(LoginViewModel.class);
        editName = findViewById(R.id.editName);
        editPhone = findViewById(R.id.editPhone);
        editPassword = findViewById(R.id.editPassword);
        editPassword.setSaveEnabled(false);
        buttonClient = findViewById(R.id.buttonClient);
        buttonAdmin = findViewById(R.id.buttonAdmin);

        // Вход клиента: нужны имя и телефон
        buttonClient.setOnClickListener(v -> {
            if (checkData()) {
                Intent intent = new Intent(
                        LoginActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });

        // Вход мастера: нужен только пароль
        buttonAdmin.setOnClickListener(v -> {
            String password = editPassword.getText().toString();

            if (password.isEmpty()) {
                editPassword.setError(getString(R.string.ui_f741291a0a));
                editPassword.requestFocus();
                return;
            }

            if (ADMIN_PASSWORD.isEmpty() || !password.equals(ADMIN_PASSWORD)) {
                editPassword.setError(getString(R.string.ui_2af151e0da));
                editPassword.requestFocus();
                Toast.makeText(
                        LoginActivity.this,
                        getString(R.string.ui_2af151e0da),
                        Toast.LENGTH_SHORT).show();
                return;
            }

            editPassword.setText("");
            Intent intent = new Intent(
                    LoginActivity.this, AdminActivity.class);
            startActivity(intent);
        });
    }

    private boolean checkData() {
        String name = editName.getText().toString().trim();
        String phone = editPhone.getText().toString().trim();

        if (name.isEmpty()) {
            editName.setError(getString(R.string.ui_4098056e62));
            editName.requestFocus();
            return false;
        }

        if (!model.validName(name)) {
            editName.setError(getString(R.string.ui_40ad10f748));
            editName.requestFocus();
            return false;
        }

        if (phone.isEmpty()) {
            editPhone.setError(getString(R.string.ui_f5c752d2cb));
            editPhone.requestFocus();
            return false;
        }

        if (!model.validPhone(phone)) {
            editPhone.setError(getString(R.string.ui_a2450bc830));
            editPhone.requestFocus();
            return false;
        }

        return true;
    }
}
