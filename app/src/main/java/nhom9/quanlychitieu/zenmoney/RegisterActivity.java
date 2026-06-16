package nhom9.quanlychitieu.zenmoney;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

public class RegisterActivity extends AppCompatActivity {

    TextInputEditText edtEmail, edtPassword, edtConfirmPassword;
    Button btnRegister;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        
        dbHelper = new DatabaseHelper(this);

        btnRegister.setOnClickListener(v -> {
            String email = edtEmail.getText().toString().trim();
            String password = edtPassword.getText().toString().trim();
            String confirmPassword = edtConfirmPassword.getText().toString().trim();

            if(TextUtils.isEmpty(email)){
                edtEmail.setError("Email không được để trống");
                return;
            }
            if(password.length() < 6){
                edtPassword.setError("Mật khẩu phải từ 6 ký tự");
                return;
            }
            if(!password.equals(confirmPassword)){
                edtConfirmPassword.setError("Mật khẩu xác nhận không khớp");
                return;
            }

            long result = dbHelper.registerUser(email, password);
            if(result != -1){
                Toast.makeText(RegisterActivity.this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
                finish(); 
            } else {
                Toast.makeText(RegisterActivity.this, "Lỗi: Email có thể đã tồn tại", Toast.LENGTH_LONG).show();
            }
        });
    }
}