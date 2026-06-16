package nhom9.quanlychitieu.zenmoney;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "ZenMoney.db";
    private static final int DATABASE_VERSION = 1;

    // Table names
    public static final String TABLE_USERS = "users";
    public static final String TABLE_CATEGORIES = "categories";
    public static final String TABLE_TRANSACTIONS = "transactions";

    // Common columns
    public static final String COLUMN_ID = "id";

    // Users columns
    public static final String COLUMN_USER_EMAIL = "email";
    public static final String COLUMN_USER_PASSWORD = "password";
    public static final String COLUMN_USER_FULLNAME = "fullname";
    public static final String COLUMN_USER_BIRTHDATE = "birthdate";
    public static final String COLUMN_USER_AVATAR = "avatar";

    // Categories columns
    public static final String COLUMN_CAT_NAME = "name";
    public static final String COLUMN_CAT_TYPE = "type"; // 0: Expense, 1: Income

    // Transactions columns
    public static final String COLUMN_TRANS_USER_ID = "user_id";
    public static final String COLUMN_TRANS_CAT_ID = "category_id";
    public static final String COLUMN_TRANS_AMOUNT = "amount";
    public static final String COLUMN_TRANS_NOTE = "note";
    public static final String COLUMN_TRANS_DATE = "date";

    // Create Table Statements
    private static final String CREATE_TABLE_USERS = "CREATE TABLE " + TABLE_USERS + "("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_USER_EMAIL + " TEXT UNIQUE,"
            + COLUMN_USER_PASSWORD + " TEXT,"
            + COLUMN_USER_FULLNAME + " TEXT,"
            + COLUMN_USER_BIRTHDATE + " TEXT,"
            + COLUMN_USER_AVATAR + " TEXT"
            + ")";

    private static final String CREATE_TABLE_CATEGORIES = "CREATE TABLE " + TABLE_CATEGORIES + "("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_CAT_NAME + " TEXT,"
            + COLUMN_CAT_TYPE + " INTEGER"
            + ")";

    private static final String CREATE_TABLE_TRANSACTIONS = "CREATE TABLE " + TABLE_TRANSACTIONS + "("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_TRANS_USER_ID + " INTEGER,"
            + COLUMN_TRANS_CAT_ID + " INTEGER,"
            + COLUMN_TRANS_AMOUNT + " REAL,"
            + COLUMN_TRANS_NOTE + " TEXT,"
            + COLUMN_TRANS_DATE + " INTEGER,"
            + "FOREIGN KEY(" + COLUMN_TRANS_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_ID + "),"
            + "FOREIGN KEY(" + COLUMN_TRANS_CAT_ID + ") REFERENCES " + TABLE_CATEGORIES + "(" + COLUMN_ID + ")"
            + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_CATEGORIES);
        db.execSQL(CREATE_TABLE_TRANSACTIONS);

        // Pre-populate default categories to simplify initial usage
        db.execSQL("INSERT INTO " + TABLE_CATEGORIES + " (name, type) VALUES ('Ăn uống', 0), ('Di chuyển', 0), ('Mua sắm', 0), ('Lương', 1), ('Thưởng', 1), ('Bán đồ', 1)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSACTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // --- User Operations ---
    public long registerUser(String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_EMAIL, email);
        values.put(COLUMN_USER_PASSWORD, password);
        return db.insert(TABLE_USERS, null, values);
    }

    public int loginCheck(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_ID}, COLUMN_USER_EMAIL + "=? AND " + COLUMN_USER_PASSWORD + "=?", new String[]{email, password}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            int id = cursor.getInt(0);
            cursor.close();
            return id;
        }
        return -1;
    }

    public Cursor getUserProfile(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_USERS, null, COLUMN_ID + "=?", new String[]{String.valueOf(userId)}, null, null, null);
    }

    public int updateUserProfile(int userId, String name, String birthDate, String avatar) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_FULLNAME, name);
        values.put(COLUMN_USER_BIRTHDATE, birthDate);
        values.put(COLUMN_USER_AVATAR, avatar);
        return db.update(TABLE_USERS, values, COLUMN_ID + "=?", new String[]{String.valueOf(userId)});
    }

    public int updatePassword(int userId, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_PASSWORD, newPassword);
        return db.update(TABLE_USERS, values, COLUMN_ID + "=?", new String[]{String.valueOf(userId)});
    }

    public boolean checkCurrentPassword(int userId, String currentPassword) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_ID}, COLUMN_ID + "=? AND " + COLUMN_USER_PASSWORD + "=?", new String[]{String.valueOf(userId), currentPassword}, null, null, null);
        boolean exists = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) cursor.close();
        return exists;
    }

    // --- Category Operations ---
    public boolean isCategoryExists(String name, int type) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_CATEGORIES, new String[]{COLUMN_ID}, 
                COLUMN_CAT_NAME + "=? COLLATE NOCASE AND " + COLUMN_CAT_TYPE + "=?", 
                new String[]{name, String.valueOf(type)}, null, null, null);
        boolean exists = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) cursor.close();
        return exists;
    }

    public long addCategory(String name, int type) {
        if (isCategoryExists(name, type)) return -1;
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_CAT_NAME, name);
        values.put(COLUMN_CAT_TYPE, type);
        return db.insert(TABLE_CATEGORIES, null, values);
    }

    public List<String> getCategories(int type) {
        List<String> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_CATEGORIES, new String[]{COLUMN_CAT_NAME}, COLUMN_CAT_TYPE + "=?", new String[]{String.valueOf(type)}, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                list.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<CategoryModel> getAllCategoryModels(int type) {
        List<CategoryModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_CATEGORIES, null, COLUMN_CAT_TYPE + "=?", new String[]{String.valueOf(type)}, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CAT_NAME));
                int catType = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CAT_TYPE));
                list.add(new CategoryModel(id, name, catType));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public int updateCategory(int id, String newName) {
        // Find the type of the category first
        SQLiteDatabase dbRead = this.getReadableDatabase();
        Cursor c = dbRead.query(TABLE_CATEGORIES, new String[]{COLUMN_CAT_TYPE}, COLUMN_ID + "=?", new String[]{String.valueOf(id)}, null, null, null);
        if (c != null && c.moveToFirst()) {
            int type = c.getInt(0);
            c.close();
            // Check if another category with the same name and type already exists
            Cursor checkCursor = dbRead.query(TABLE_CATEGORIES, new String[]{COLUMN_ID}, 
                    COLUMN_CAT_NAME + "=? COLLATE NOCASE AND " + COLUMN_CAT_TYPE + "=? AND " + COLUMN_ID + "!=?", 
                    new String[]{newName, String.valueOf(type), String.valueOf(id)}, null, null, null);
            if (checkCursor != null && checkCursor.getCount() > 0) {
                checkCursor.close();
                return 0; // Failure due to duplicate
            }
            if (checkCursor != null) checkCursor.close();
        } else {
            if (c != null) c.close();
            return 0;
        }

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_CAT_NAME, newName);
        return db.update(TABLE_CATEGORIES, values, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
    }

    public void deleteCategory(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_CATEGORIES, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
    }

    public int getCategoryId(String name) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_CATEGORIES, new String[]{COLUMN_ID}, COLUMN_CAT_NAME + "=?", new String[]{name}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            int id = cursor.getInt(0);
            cursor.close();
            return id;
        }
        return -1;
    }

    // --- Transaction Operations ---
    public long insertTransaction(int userId, int catId, double amount, String note, long date) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TRANS_USER_ID, userId);
        values.put(COLUMN_TRANS_CAT_ID, catId);
        values.put(COLUMN_TRANS_AMOUNT, amount);
        values.put(COLUMN_TRANS_NOTE, note);
        values.put(COLUMN_TRANS_DATE, date);
        return db.insert(TABLE_TRANSACTIONS, null, values);
    }

    public List<TransactionModel> getAllTransactions(int userId) {
        List<TransactionModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT t.*, c.name as cat_name, c.type as cat_type FROM " + TABLE_TRANSACTIONS + " t " +
                "JOIN " + TABLE_CATEGORIES + " c ON t." + COLUMN_TRANS_CAT_ID + " = c." + COLUMN_ID + " " +
                "WHERE t." + COLUMN_TRANS_USER_ID + " = ? ORDER BY t." + COLUMN_TRANS_DATE + " DESC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

        if (cursor.moveToFirst()) {
            do {
                TransactionModel model = new TransactionModel();
                model.setId(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                model.setAmount(String.valueOf(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_TRANS_AMOUNT))));
                model.setCategory(cursor.getString(cursor.getColumnIndexOrThrow("cat_name")));
                model.setNote(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TRANS_NOTE)));
                model.setType(cursor.getInt(cursor.getColumnIndexOrThrow("cat_type")) == 1 ? "INCOME" : "EXPENSE");
                model.setTime(new Date(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_TRANS_DATE))));
                list.add(model);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public int updateTransaction(int id, double amount, String note, int catId, long date) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TRANS_AMOUNT, amount);
        values.put(COLUMN_TRANS_NOTE, note);
        values.put(COLUMN_TRANS_CAT_ID, catId);
        values.put(COLUMN_TRANS_DATE, date);
        return db.update(TABLE_TRANSACTIONS, values, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
    }

    public void deleteTransaction(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_TRANSACTIONS, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
    }
}
