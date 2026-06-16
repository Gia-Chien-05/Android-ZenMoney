package nhom9.quanlychitieu.zenmoney;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AddFragment extends Fragment {

    EditText edtAmount, edtNote, edtNewCategory;
    RadioGroup radioType;
    Spinner spCategory;
    Button btnSave, btnAddCategory;
    ImageView btnManageCategory;
    TextView txtTime;
    ProgressBar progressBarScan;

    DatabaseHelper dbHelper;
    int userId = -1;

    ArrayAdapter<String> adapter;
    Calendar selectedCalendar = Calendar.getInstance();

    private SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dbHelper = new DatabaseHelper(requireContext());
        SharedPreferences prefs = requireActivity().getSharedPreferences("ZenMoneyPrefs", Context.MODE_PRIVATE);
        userId = prefs.getInt("userId", -1);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View viewAdd = inflater.inflate(R.layout.fragment_add, container, false);

        edtAmount = viewAdd.findViewById(R.id.edtAmount);
        edtNote = viewAdd.findViewById(R.id.edtNote);
        edtNewCategory = viewAdd.findViewById(R.id.edtNewCategory);
        radioType = viewAdd.findViewById(R.id.radioType);
        spCategory = viewAdd.findViewById(R.id.spCategory);
        btnSave = viewAdd.findViewById(R.id.btnSave);
        btnAddCategory = viewAdd.findViewById(R.id.btnAddCategory);
        btnManageCategory = viewAdd.findViewById(R.id.btnManageCategory);
        txtTime = viewAdd.findViewById(R.id.txtDate);
        progressBarScan = viewAdd.findViewById(R.id.progressBarScan);

        txtTime.setText(sdf.format(selectedCalendar.getTime()));

        // BỘ LẮNG NGHE ĐÃ ĐƯỢC FIX LỖI NHẢY SỐ
        edtAmount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                // 1. GỠ BỘ LẮNG NGHE RA TRƯỚC để tránh lặp vô hạn và tránh xung đột bàn phím
                edtAmount.removeTextChangedListener(this);

                try {
                    String input = s.toString();

                    // Lọc bỏ mọi thứ không phải là số
                    String cleanString = input.replaceAll("[^\\d]", "");

                    if (cleanString.isEmpty()) {
                        edtAmount.setText("");
                    } else {
                        // Lưu lại vị trí con trỏ chuột từ cuối lên
                        int selectionFromEnd = input.length() - edtAmount.getSelectionEnd();

                        long parsed = Long.parseLong(cleanString);

                        // Ép định dạng tiền tệ
                        DecimalFormat formatter = new DecimalFormat("#,##0");
                        String formatted = formatter.format(parsed).replace(",", ".");

                        // Set lại text mới (Lúc này an toàn vì đã gỡ Listener)
                        edtAmount.setText(formatted);

                        // Đặt lại con trỏ chuột
                        int newSelection = formatted.length() - selectionFromEnd;
                        if (newSelection < 0) newSelection = 0;
                        if (newSelection > formatted.length()) newSelection = formatted.length();

                        edtAmount.setSelection(newSelection);
                    }
                } catch (NumberFormatException e) {
                    e.printStackTrace();
                }

                // 2. GẮN LẠI BỘ LẮNG NGHE
                edtAmount.addTextChangedListener(this);
            }
        });
        txtTime.setOnClickListener(v -> {
            if (getContext() == null) return;
            DatePickerDialog datePicker = new DatePickerDialog(
                    getContext(),
                    (view, year, month, dayOfMonth) -> {
                        selectedCalendar.set(Calendar.YEAR, year);
                        selectedCalendar.set(Calendar.MONTH, month);
                        selectedCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);

                        TimePickerDialog timePicker = new TimePickerDialog(
                                getContext(),
                                (view1, hour, minute) -> {
                                    selectedCalendar.set(Calendar.HOUR_OF_DAY, hour);
                                    selectedCalendar.set(Calendar.MINUTE, minute);
                                    txtTime.setText(sdf.format(selectedCalendar.getTime()));
                                },
                                selectedCalendar.get(Calendar.HOUR_OF_DAY),
                                selectedCalendar.get(Calendar.MINUTE),
                                true
                        );
                        timePicker.show();
                    },
                    selectedCalendar.get(Calendar.YEAR),
                    selectedCalendar.get(Calendar.MONTH),
                    selectedCalendar.get(Calendar.DAY_OF_MONTH)
            );
            datePicker.show();
        });

        loadCategories(radioType.getCheckedRadioButtonId() == R.id.rbIncome);

        radioType.setOnCheckedChangeListener((group, checkedId) -> {
            loadCategories(checkedId == R.id.rbIncome);
            edtAmount.setVisibility(View.GONE);
            edtNote.setVisibility(View.GONE);
            btnSave.setVisibility(View.GONE);
            edtNewCategory.setVisibility(View.GONE);
            btnAddCategory.setVisibility(View.GONE);
        });

        spCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (spCategory.getSelectedItem() == null) return;
                String selected = spCategory.getSelectedItem().toString();

                if (selected.equals("+ Thêm danh mục")) {
                    edtNewCategory.setVisibility(View.VISIBLE);
                    btnAddCategory.setVisibility(View.VISIBLE);
                    edtAmount.setVisibility(View.GONE);
                    edtNote.setVisibility(View.GONE);
                    btnSave.setVisibility(View.GONE);
                } else {
                    edtNewCategory.setVisibility(View.GONE);
                    btnAddCategory.setVisibility(View.GONE);
                    edtAmount.setVisibility(View.VISIBLE);
                    edtNote.setVisibility(View.VISIBLE);
                    btnSave.setVisibility(View.VISIBLE);
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnManageCategory.setOnClickListener(v -> {
            showManageCategoryDialog();
        });

        btnAddCategory.setOnClickListener(v -> {
            String newCategory = edtNewCategory.getText().toString().trim();
            if (newCategory.isEmpty()) {
                edtNewCategory.setError("Nhập danh mục");
                return;
            }

            int type = (radioType.getCheckedRadioButtonId() == R.id.rbIncome) ? 1 : 0;

            long result = dbHelper.addCategory(newCategory, type);
            if (result != -1) {
                Toast.makeText(getContext(), "Đã thêm danh mục", Toast.LENGTH_SHORT).show();
                edtNewCategory.setText("");
                loadCategories(type == 1);
            } else {
                if (dbHelper.isCategoryExists(newCategory, type)) {
                    Toast.makeText(getContext(), "Danh mục '" + newCategory + "' đã tồn tại!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getContext(), "Thêm danh mục thất bại", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnSave.setOnClickListener(v -> {
            // Nhớ gỡ dấu chấm ra trước khi lưu database nhé!
            String amountStr = edtAmount.getText().toString().replace(".", "").trim();
            String note = edtNote.getText().toString().trim();

            if (amountStr.isEmpty()) {
                edtAmount.setError("Nhập số tiền");
                return;
            }

            double amount = Double.parseDouble(amountStr);
            String categoryName = spCategory.getSelectedItem() != null ? spCategory.getSelectedItem().toString() : "";
            int catId = dbHelper.getCategoryId(categoryName);

            if (userId != -1 && catId != -1) {
                long result = dbHelper.insertTransaction(userId, catId, amount, note, selectedCalendar.getTimeInMillis());
                if (result != -1) {
                    Toast.makeText(getContext(), "Lưu thành công", Toast.LENGTH_SHORT).show();
                    edtAmount.setText("");
                    edtNote.setText("");
                    selectedCalendar = Calendar.getInstance();
                    txtTime.setText(sdf.format(selectedCalendar.getTime()));
                } else {
                    Toast.makeText(getContext(), "Lưu thất bại", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(getContext(), "Lỗi người dùng hoặc danh mục", Toast.LENGTH_SHORT).show();
            }
        });

        return viewAdd;
    }

    private void showManageCategoryDialog() {
        int type = (radioType.getCheckedRadioButtonId() == R.id.rbIncome) ? 1 : 0;
        List<CategoryModel> categories = dbHelper.getAllCategoryModels(type);

        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_manage_category, null);
        RecyclerView rvCategories = dialogView.findViewById(R.id.rvManageCategories);
        rvCategories.setLayoutManager(new LinearLayoutManager(requireContext()));

        CategoryAdapter categoryAdapter = new CategoryAdapter(categories, new CategoryAdapter.CategoryActionListener() {
            @Override
            public void onEdit(CategoryModel category) {
                showEditCategoryDialog(category);
            }

            @Override
            public void onDelete(CategoryModel category) {
                new AlertDialog.Builder(requireContext())
                        .setTitle("Xóa danh mục")
                        .setMessage("Bạn có chắc muốn xóa '" + category.getName() + "'? Các giao dịch thuộc danh mục này sẽ bị ảnh hưởng.")
                        .setPositiveButton("Xóa", (dialog, which) -> {
                            dbHelper.deleteCategory(category.getId());
                            loadCategories(type == 1);
                            showManageCategoryDialog(); // Refresh dialog
                        })
                        .setNegativeButton("Hủy", null)
                        .show();
            }
        });
        rvCategories.setAdapter(categoryAdapter);

        new AlertDialog.Builder(requireContext())
                .setTitle("Quản lý danh mục")
                .setView(dialogView)
                .setPositiveButton("Đóng", null)
                .show();
    }

    private void showEditCategoryDialog(CategoryModel category) {
        EditText edtName = new EditText(requireContext());
        edtName.setText(category.getName());
        edtName.setPadding(50, 20, 50, 20);

        new AlertDialog.Builder(requireContext())
                .setTitle("Sửa tên danh mục")
                .setView(edtName)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String newName = edtName.getText().toString().trim();
                    if (!newName.isEmpty()) {
                        int result = dbHelper.updateCategory(category.getId(), newName);
                        if (result > 0) {
                            loadCategories(category.getType() == 1);
                            showManageCategoryDialog(); // Refresh
                        } else {
                            Toast.makeText(getContext(), "Tên danh mục đã tồn tại!", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void loadCategories(boolean isIncome) {
        int type = isIncome ? 1 : 0;
        List<String> categories = dbHelper.getCategories(type);
        ArrayList<String> list = new ArrayList<>(categories);
        list.add("+ Thêm danh mục");

        if (getContext() != null) {
            adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, list);
            spCategory.setAdapter(adapter);
        }
    }
}