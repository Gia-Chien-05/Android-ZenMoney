package nhom9.quanlychitieu.zenmoney;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    TextInputEditText edtEmail, edtPassword;
    Button btnLogin;
    TextView txtRegister, txtForgotPassword;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        txtRegister = findViewById(R.id.txtRegister);
        txtForgotPassword = findViewById(R.id.txtForgotPassword);

        dbHelper = new DatabaseHelper(this);

        btnLogin.setOnClickListener(v -> {
            String email = edtEmail.getText().toString().trim();
            String password = edtPassword.getText().toString().trim();

            if(TextUtils.isEmpty(email)){
                edtEmail.setError("Vui lòng nhập email!");
                return;
            }

            if(TextUtils.isEmpty(password)){
                edtPassword.setError("Vui lòng nhập mật khẩu!");
                return;
            }

            int userId = dbHelper.loginCheck(email, password);
            if(userId != -1){
                SharedPreferences prefs = getSharedPreferences("ZenMoneyPrefs", Context.MODE_PRIVATE);
                prefs.edit().putInt("userId", userId).apply();
                prefs.edit().putString("userEmail", email).apply();

                Toast.makeText(LoginActivity.this, "Chào mừng bạn đến với ZenMoney", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(LoginActivity.this, "Email hoặc mật khẩu không đúng", Toast.LENGTH_LONG).show();
            }
        });

        txtRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        txtForgotPassword.setOnClickListener(v -> {
            Toast.makeText(this, "Tính năng reset mật khẩu hiện chưa hỗ trợ trong bản Offline", Toast.LENGTH_SHORT).show();
        });
    }
}