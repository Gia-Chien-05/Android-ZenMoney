package nhom9.quanlychitieu.zenmoney;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;

public class HomeFragment extends Fragment {

    TextView txtBalance, txtIncome, txtExpense, txtMonth;
    ImageView btnPrevMonth, btnNextMonth;

    EditText edtSearch;
    RecyclerView rvTransaction;

    List<TransactionModel> list = new ArrayList<>();
    List<TransactionModel> fullList = new ArrayList<>();
    TransactionAdapter adapter;

    DatabaseHelper dbHelper;
    int userId = -1;

    Calendar selectedCalendar = Calendar.getInstance();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View viewHome = inflater.inflate(R.layout.fragment_home, container, false);

        // ánh xạ
        txtBalance = viewHome.findViewById(R.id.txtBalance);
        txtIncome = viewHome.findViewById(R.id.txtIncome);
        txtExpense = viewHome.findViewById(R.id.txtExpense);
        txtMonth = viewHome.findViewById(R.id.txtMonth);

        edtSearch = viewHome.findViewById(R.id.edtSearch);
        rvTransaction = viewHome.findViewById(R.id.rvTransaction);

        rvTransaction.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new TransactionAdapter(list, new TransactionAdapter.TransactionActionListener() {
            @Override
            public void onEdit(TransactionModel transaction) {
                editTransaction(transaction);
            }

            @Override
            public void onDelete(TransactionModel transaction) {
                new AlertDialog.Builder(requireContext())
                        .setTitle("Xác nhận xóa")
                        .setMessage("Bạn có chắc chắn muốn xóa giao dịch này?")
                        .setPositiveButton("Xóa", (dialog, which) -> {
                            deleteTransaction(transaction);
                        })
                        .setNegativeButton("Hủy", null)
                        .show();
            }
        });
        rvTransaction.setAdapter(adapter);

        dbHelper = new DatabaseHelper(requireContext());
        SharedPreferences prefs = requireActivity().getSharedPreferences("ZenMoneyPrefs", Context.MODE_PRIVATE);
        userId = prefs.getInt("userId", -1);

        if (userId == -1) {
            txtBalance.setText("Chưa đăng nhập");
            return viewHome;
        }

        updateMonthText();
        loadTransactions();

        btnPrevMonth = viewHome.findViewById(R.id.btnPrevMonth);
        btnNextMonth = viewHome.findViewById(R.id.btnNextMonth);

        btnPrevMonth.setOnClickListener(v -> {
            selectedCalendar.add(Calendar.MONTH, -1);
            updateMonthText();
            loadTransactions();
        });

        btnNextMonth.setOnClickListener(v -> {
            selectedCalendar.add(Calendar.MONTH, 1);
            updateMonthText();
            loadTransactions();
        });

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterList(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        return viewHome;
    }

    // ================= LOAD DATA =================
    private void loadTransactions() {
        if (userId == -1) return;

        Calendar start = (Calendar) selectedCalendar.clone();
        start.set(Calendar.DAY_OF_MONTH, 1);
        start.set(Calendar.HOUR_OF_DAY, 0);
        start.set(Calendar.MINUTE, 0);
        start.set(Calendar.SECOND, 0);

        Calendar end = (Calendar) start.clone();
        end.add(Calendar.MONTH, 1);

        List<TransactionModel> allFromDb = dbHelper.getAllTransactions(userId);
        fullList.clear();
        list.clear();

        double income = 0;
        double expense = 0;

        for (TransactionModel t : allFromDb) {
            Date date = t.getTime();
            if (date.after(start.getTime()) && date.before(end.getTime())) {
                list.add(t);
                fullList.add(t);

                try {
                    double amount = Double.parseDouble(t.getAmount());
                    if ("INCOME".equals(t.getType())) income += amount;
                    else expense += amount;
                } catch (Exception ignored) {}
            }
        }

        DecimalFormat f = new DecimalFormat("#,###");
        String incomeText = f.format(income).replace(",", ".");
        String expenseText = f.format(expense).replace(",", ".");
        String balanceText = f.format(income - expense).replace(",", ".");

        txtIncome.setText(incomeText + "đ");
        txtExpense.setText(expenseText + "đ");
        txtBalance.setText(balanceText + "đ");

        Collections.sort(list, (a, b) -> b.getTime().compareTo(a.getTime()));
        adapter.updateList(list);
    }

    // ================= MONTH =================
    private void updateMonthText() {
        SimpleDateFormat sdf = new SimpleDateFormat("MM/yyyy", Locale.getDefault());
        txtMonth.setText("Tháng " + sdf.format(selectedCalendar.getTime()));
    }

    // ================= SEARCH =================
    private void filterList(String text) {
        List<TransactionModel> filtered = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

        for (TransactionModel t : fullList) {
            String cat = t.getCategory() == null ? "" : t.getCategory();
            String type = t.getType() == null ? "" : t.getType();
            String note = t.getNote() == null ? "" : t.getNote();
            String timeStr = t.getTime() != null ? sdf.format(t.getTime()) : "";

            if (cat.toLowerCase().contains(text.toLowerCase())
                    || type.toLowerCase().contains(text.toLowerCase())
                    || note.toLowerCase().contains(text.toLowerCase())
                    || timeStr.contains(text)) {
                filtered.add(t);
            }
        }
        list.clear();
        list.addAll(filtered);
        adapter.updateList(list);
    }

    // ================= DELETE =================
    private void deleteTransaction(TransactionModel t) {
        dbHelper.deleteTransaction(Integer.parseInt(t.getId()));
        Toast.makeText(getContext(), "Đã xóa", Toast.LENGTH_SHORT).show();
        loadTransactions();
    }

    private void editTransaction(TransactionModel transaction) {
        View view = LayoutInflater.from(requireContext())
                .inflate(R.layout.fragment_edit, null);

        EditText edtAmount = view.findViewById(R.id.edtAmount);
        edtAmount.addTextChangedListener(new TextWatcher() {
            private String current = "";
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                if (!s.toString().equals(current)) {
                    edtAmount.removeTextChangedListener(this);
                    String clean = s.toString().replace(".", "");
                    if (clean.isEmpty()) {
                        current = "";
                        edtAmount.setText("");
                        edtAmount.addTextChangedListener(this);
                        return;
                    }
                    try {
                        long value = Long.parseLong(clean);
                        java.text.DecimalFormat formatter = new java.text.DecimalFormat("#,###");
                        String formatted = formatter.format(value).replace(",", ".");
                        current = formatted;
                        edtAmount.setText(formatted);
                        edtAmount.setSelection(formatted.length());
                    } catch (Exception e) { e.printStackTrace(); }
                    edtAmount.addTextChangedListener(this);
                }
            }
        });

        EditText edtNote = view.findViewById(R.id.edtNote);
        TextView txtTime = view.findViewById(R.id.txtTime);
        Spinner spCategory = view.findViewById(R.id.spCategory);
        RadioGroup radioType = view.findViewById(R.id.radioType);
        RadioButton rbIncome = view.findViewById(R.id.rbIncome);
        RadioButton rbExpense = view.findViewById(R.id.rbExpense);

        // DATA CŨ
        double amountVal = Double.parseDouble(transaction.getAmount());
        java.text.DecimalFormat formatter = new java.text.DecimalFormat("#,###");
        edtAmount.setText(formatter.format(amountVal).replace(",", "."));
        edtNote.setText(transaction.getNote());

        boolean isIncome = "INCOME".equals(transaction.getType());
        rbIncome.setChecked(isIncome);
        rbExpense.setChecked(!isIncome);

        Calendar calendar = Calendar.getInstance();
        if (transaction.getTime() != null)
            calendar.setTime(transaction.getTime());

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        txtTime.setText(sdf.format(calendar.getTime()));

        txtTime.setOnClickListener(v -> {
            DatePickerDialog dp = new DatePickerDialog(requireContext(), (view1, y, m, d) -> {
                calendar.set(Calendar.YEAR, y);
                calendar.set(Calendar.MONTH, m);
                calendar.set(Calendar.DAY_OF_MONTH, d);
                TimePickerDialog tp = new TimePickerDialog(requireContext(), (v2, h, min) -> {
                    calendar.set(Calendar.HOUR_OF_DAY, h);
                    calendar.set(Calendar.MINUTE, min);
                    txtTime.setText(sdf.format(calendar.getTime()));
                }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true);
                tp.show();
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
            dp.show();
        });

        radioType.setOnCheckedChangeListener((group, checkedId) -> {
            loadCategoriesIntoSpinner(spCategory, checkedId == R.id.rbIncome, transaction.getCategory());
        });

        loadCategoriesIntoSpinner(spCategory, isIncome, transaction.getCategory());

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle("Sửa giao dịch")
                .setView(view)
                .setPositiveButton("Lưu", null)
                .setNegativeButton("Hủy", null)
                .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String amountStr = edtAmount.getText().toString().replace(".", "").trim();
            if (amountStr.isEmpty()) {
                edtAmount.setError("Nhập số tiền");
                return;
            }

            double newAmount = Double.parseDouble(amountStr);
            String categoryName = spCategory.getSelectedItem().toString();
            int catId = dbHelper.getCategoryId(categoryName);

            if (catId != -1) {
                dbHelper.updateTransaction(Integer.parseInt(transaction.getId()), newAmount, edtNote.getText().toString(), catId, calendar.getTimeInMillis());
                Toast.makeText(getContext(), "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                loadTransactions();
                dialog.dismiss();
            }
        });
    }

    private void loadCategoriesIntoSpinner(Spinner spinner, boolean isIncome, String selectedCategory) {
        int type = isIncome ? 1 : 0;
        List<String> categories = dbHelper.getCategories(type);
        ArrayAdapter<String> ad = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, categories);
        spinner.setAdapter(ad);
        
        int pos = categories.indexOf(selectedCategory);
        if (pos != -1) spinner.setSelection(pos);
    }
}
