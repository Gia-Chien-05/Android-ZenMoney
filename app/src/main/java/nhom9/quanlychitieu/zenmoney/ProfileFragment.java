package nhom9.quanlychitieu.zenmoney;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class ProfileFragment extends Fragment {

    androidx.constraintlayout.widget.ConstraintLayout layoutViewProfile, layoutEditProfile;

    TextView txtHeaderName, btnViewInfo;
    ImageView imgAvatar;
    CardView cardAvatarClick;

    TextView txtViewEmail, txtViewName, txtViewBirth;
    Button btnGoToEdit;

    EditText edtEmailProfile, edtFullName;
    EditText edtCurrentPassword, edtNewPassword, edtConfirmPassword;
    TextView txtBirthDate;
    Button btnUpdateProfile, btnBackToView;

    Button btnLogout;

    DatabaseHelper dbHelper;
    int userId = -1;
    String encodedImage = "";

    String currentName = "Người dùng";
    String currentBirth = "Chưa cập nhật";

    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    private final ActivityResultLauncher<androidx.activity.result.PickVisualMediaRequest> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    try {
                        InputStream inputStream = requireContext().getContentResolver().openInputStream(uri);
                        Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                        imgAvatar.setImageTintList(null);
                        imgAvatar.setPadding(0, 0, 0, 0);
                        imgAvatar.setImageBitmap(bitmap);
                        encodedImage = encodeImageToBase64(bitmap);
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(requireContext(), "Không thể tải ảnh này", Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @SuppressLint("ClickableViewAccessibility")
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        layoutViewProfile = view.findViewById(R.id.layoutViewProfile);
        layoutEditProfile = view.findViewById(R.id.layoutEditProfile);

        txtHeaderName = view.findViewById(R.id.txtHeaderName);
        btnViewInfo = view.findViewById(R.id.btnViewInfo);
        imgAvatar = view.findViewById(R.id.imgAvatar);
        cardAvatarClick = view.findViewById(R.id.cardAvatarClick);

        txtViewEmail = view.findViewById(R.id.txtViewEmail);
        txtViewName = view.findViewById(R.id.txtViewName);
        txtViewBirth = view.findViewById(R.id.txtViewBirth);
        btnGoToEdit = view.findViewById(R.id.btnGoToEdit);

        edtEmailProfile = view.findViewById(R.id.edtEmailProfile);
        edtFullName = view.findViewById(R.id.edtFullName);
        txtBirthDate = view.findViewById(R.id.txtBirthDate);

        edtCurrentPassword = view.findViewById(R.id.edtCurrentPassword);
        edtNewPassword = view.findViewById(R.id.edtNewPassword);
        edtConfirmPassword = view.findViewById(R.id.edtConfirmPassword);

        btnUpdateProfile = view.findViewById(R.id.btnUpdateProfile);
        btnBackToView = view.findViewById(R.id.btnBackToView);
        btnLogout = view.findViewById(R.id.btnLogout);

        dbHelper = new DatabaseHelper(requireContext());
        SharedPreferences prefs = requireActivity().getSharedPreferences("ZenMoneyPrefs", Context.MODE_PRIVATE);
        userId = prefs.getInt("userId", -1);

        if (userId != -1) {
            loadUserProfile();
        }

        btnViewInfo.setOnClickListener(v -> {
            layoutViewProfile.setVisibility(View.VISIBLE);
            layoutEditProfile.setVisibility(View.GONE);
            cardAvatarClick.setClickable(false);
        });

        btnGoToEdit.setOnClickListener(v -> {
            edtFullName.setText(currentName.equals("Người dùng") ? "" : currentName);
            txtBirthDate.setText(currentBirth.equals("Chưa cập nhật") ? "" : currentBirth);

            edtCurrentPassword.setText("");
            edtNewPassword.setText("");
            edtConfirmPassword.setText("");

            layoutViewProfile.setVisibility(View.GONE);
            layoutEditProfile.setVisibility(View.VISIBLE);
            cardAvatarClick.setClickable(true);
        });

        cardAvatarClick.setOnClickListener(v -> {
            pickImageLauncher.launch(new androidx.activity.result.PickVisualMediaRequest.Builder()
                    .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                    .build());
        });

        txtBirthDate.setOnClickListener(v -> showDatePickerDialog());

        btnBackToView.setOnClickListener(v -> {
            layoutViewProfile.setVisibility(View.VISIBLE);
            layoutEditProfile.setVisibility(View.GONE);
            cardAvatarClick.setClickable(false);
            loadUserProfile();
        });

        btnUpdateProfile.setOnClickListener(v -> {
            if (userId == -1) {
                Toast.makeText(requireContext(), "Lỗi: Không tìm thấy người dùng", Toast.LENGTH_SHORT).show();
                return;
            }

            String fullName = edtFullName.getText().toString().trim();
            String birthDate = txtBirthDate.getText().toString().trim();
            String currentPwd = edtCurrentPassword.getText().toString();
            String newPwd = edtNewPassword.getText().toString();
            String confirmPwd = edtConfirmPassword.getText().toString();

            if (fullName.isEmpty()) {
                edtFullName.setError("Vui lòng nhập họ và tên");
                return;
            }

            boolean isAttemptingPasswordChange = !currentPwd.isEmpty() || !newPwd.isEmpty() || !confirmPwd.isEmpty();
            boolean passwordUpdateSuccess = true;

            if (isAttemptingPasswordChange) {
                if (currentPwd.isEmpty()) {
                    edtCurrentPassword.setError("Vui lòng nhập mật khẩu hiện tại");
                    edtCurrentPassword.requestFocus();
                    return;
                }

                if (!dbHelper.checkCurrentPassword(userId, currentPwd)) {
                    edtCurrentPassword.setError("Mật khẩu hiện tại không đúng");
                    Toast.makeText(requireContext(), "Mật khẩu hiện tại không chính xác!", Toast.LENGTH_LONG).show();
                    return;
                }

                if (newPwd.isEmpty()) {
                    edtNewPassword.setError("Vui lòng nhập mật khẩu mới");
                    return;
                }

                if (newPwd.length() < 6) {
                    edtNewPassword.setError("Mật khẩu mới phải từ 6 ký tự");
                    return;
                }

                if (!newPwd.equals(confirmPwd)) {
                    edtConfirmPassword.setError("Mật khẩu xác nhận không khớp");
                    return;
                }

                if (dbHelper.updatePassword(userId, newPwd) <= 0) {
                    passwordUpdateSuccess = false;
                }
            }

            if (!passwordUpdateSuccess) {
                Toast.makeText(requireContext(), "Lỗi khi cập nhật mật khẩu!", Toast.LENGTH_LONG).show();
                return;
            }

            int profileResult = dbHelper.updateUserProfile(userId, fullName, birthDate, encodedImage);

            if (profileResult > 0) {
                Toast.makeText(requireContext(), "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                loadUserProfile();
                layoutViewProfile.setVisibility(View.VISIBLE);
                layoutEditProfile.setVisibility(View.GONE);
                cardAvatarClick.setClickable(false);

                edtCurrentPassword.setText("");
                edtNewPassword.setText("");
                edtConfirmPassword.setText("");
            } else {
                Toast.makeText(requireContext(), "Lỗi khi cập nhật thông tin hồ sơ!", Toast.LENGTH_LONG).show();
            }
        });

        btnLogout.setOnClickListener(v -> {
            prefs.edit().clear().apply();
            Intent intent = new Intent(requireActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            requireActivity().finish();
        });

        return view;
    }

    private void showDatePickerDialog() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        String currentText = txtBirthDate.getText().toString();
        if (!currentText.isEmpty() && !currentText.equals("Chưa cập nhật")) {
            try {
                java.util.Date date = sdf.parse(currentText);
                if (date != null) {
                    c.setTime(date);
                    year = c.get(Calendar.YEAR);
                    month = c.get(Calendar.MONTH);
                    day = c.get(Calendar.DAY_OF_MONTH);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        DatePickerDialog datePickerDialog = new DatePickerDialog(requireContext(),
                (view, year1, monthOfYear, dayOfMonth) -> {
                    Calendar selectedDate = Calendar.getInstance();
                    selectedDate.set(year1, monthOfYear, dayOfMonth);
                    txtBirthDate.setText(sdf.format(selectedDate.getTime()));
                }, year, month, day);
        datePickerDialog.show();
    }

    private void loadUserProfile() {
        Cursor cursor = dbHelper.getUserProfile(userId);
        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    String email = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_EMAIL));
                    String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_FULLNAME));
                    String birth = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_BIRTHDATE));
                    String avatarStr = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_AVATAR));

                    txtViewEmail.setText("Email: " + email);
                    edtEmailProfile.setText(email);

                    if (name != null && !name.isEmpty()) {
                        currentName = name;
                        txtHeaderName.setText(name);
                        txtViewName.setText("Họ và tên: " + name);
                    } else {
                        currentName = "Người dùng";
                        txtHeaderName.setText(currentName);
                        txtViewName.setText("Họ và tên: " + currentName);
                    }

                    if (birth != null && !birth.isEmpty()) {
                        currentBirth = birth;
                        txtViewBirth.setText("Ngày sinh: " + birth);
                    } else {
                        currentBirth = "Chưa cập nhật";
                        txtViewBirth.setText("Ngày sinh: " + currentBirth);
                    }

                    if (avatarStr != null && !avatarStr.isEmpty()) {
                        encodedImage = avatarStr;
                        byte[] decodedBytes = Base64.decode(avatarStr, Base64.DEFAULT);
                        Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
                        imgAvatar.setImageTintList(null);
                        imgAvatar.setPadding(0, 0, 0, 0);
                        imgAvatar.setImageBitmap(bitmap);
                    }
                }
            } finally {
                cursor.close(); // Đảm bảo Cursor luôn được đóng để tránh rò rỉ bộ nhớ
            }
        }
    }

    private String encodeImageToBase64(Bitmap bitmap) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 50, byteArrayOutputStream);
        byte[] byteArray = byteArrayOutputStream.toByteArray();
        return Base64.encodeToString(byteArray, Base64.DEFAULT);
    }
}