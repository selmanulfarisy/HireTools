package com.example.hiretools; // Change this to match your actual package name

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;


public class DatabaseHelper extends SQLiteOpenHelper {

    // Database Name and Version
    private static final String DATABASE_NAME = "HireTools.db";
    private static final int DATABASE_VERSION = 2; // Bumped from 1 to 2

    // --- TABLE NAMES ---
    public static final String TABLE_USERS = "users";
    public static final String TABLE_TOOLS = "tools";
    public static final String TABLE_BOOKINGS = "bookings";

    // --- USERS TABLE COLUMNS ---
    public static final String COL_USER_ID = "user_id";
    public static final String COL_USER_NAME = "name";
    public static final String COL_USER_EMAIL = "email";
    public static final String COL_USER_PHONE = "phone";
    public static final String COL_USER_PASSWORD = "password";
    public static final String COL_USER_ROLE = "role"; // Admin, Owner, Renter
    public static final String COL_USER_ADDRESS = "address";

    // --- TOOLS TABLE COLUMNS ---
    public static final String COL_TOOL_ID = "tool_id";
    public static final String COL_TOOL_OWNER_ID = "owner_id"; // Foreign key linking to Users
    public static final String COL_TOOL_TITLE = "title";
    public static final String COL_TOOL_DESCRIPTION = "description";
    public static final String COL_TOOL_CATEGORY = "category";
    public static final String COL_TOOL_RENT_PER_DAY = "rent_per_day";
    public static final String COL_TOOL_STATUS = "status"; // Available, Rented

    public static final String COL_TOOL_IMAGE = "image_path";

    // --- BOOKINGS TABLE COLUMNS ---
    public static final String COL_BOOKING_ID = "booking_id";
    public static final String COL_BOOKING_TOOL_ID = "tool_id"; // Foreign key linking to Tools
    public static final String COL_BOOKING_RENTER_ID = "renter_id"; // Foreign key linking to Users
    public static final String COL_BOOKING_START_DATE = "start_date";
    public static final String COL_BOOKING_END_DATE = "end_date";
    public static final String COL_BOOKING_TOTAL_AMOUNT = "total_amount";
    public static final String COL_BOOKING_STATUS = "booking_status"; // Pending, Approved, Completed, Cancelled

    // --- SQL CREATE TABLE STATEMENTS ---

    // 1. Create Users Table
    private static final String CREATE_TABLE_USERS = "CREATE TABLE " + TABLE_USERS + " ("
            + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COL_USER_NAME + " TEXT, "
            + COL_USER_EMAIL + " TEXT UNIQUE, "
            + COL_USER_PHONE + " TEXT, "
            + COL_USER_PASSWORD + " TEXT, "
            + COL_USER_ROLE + " TEXT, "
            + COL_USER_ADDRESS + " TEXT"
            + ");";


    // 2. Create Tools Table (Updated with Image Path)
    private static final String CREATE_TABLE_TOOLS = "CREATE TABLE " + TABLE_TOOLS + " ("
            + COL_TOOL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COL_TOOL_OWNER_ID + " INTEGER, "
            + COL_TOOL_TITLE + " TEXT, "
            + COL_TOOL_DESCRIPTION + " TEXT, "
            + COL_TOOL_CATEGORY + " TEXT, "
            + COL_TOOL_RENT_PER_DAY + " REAL, "
            + COL_TOOL_STATUS + " TEXT, "
            + COL_TOOL_IMAGE + " TEXT, " // <-- Added this line
            + "FOREIGN KEY(" + COL_TOOL_OWNER_ID + ") REFERENCES " + TABLE_USERS + "(" + COL_USER_ID + ")"
            + ");";

    // 3. Create Bookings Table
    private static final String CREATE_TABLE_BOOKINGS = "CREATE TABLE " + TABLE_BOOKINGS + " ("
            + COL_BOOKING_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COL_BOOKING_TOOL_ID + " INTEGER, "
            + COL_BOOKING_RENTER_ID + " INTEGER, "
            + COL_BOOKING_START_DATE + " TEXT, "
            + COL_BOOKING_END_DATE + " TEXT, "
            + COL_BOOKING_TOTAL_AMOUNT + " REAL, "
            + COL_BOOKING_STATUS + " TEXT, "
            + "FOREIGN KEY(" + COL_BOOKING_TOOL_ID + ") REFERENCES " + TABLE_TOOLS + "(" + COL_TOOL_ID + "), "
            + "FOREIGN KEY(" + COL_BOOKING_RENTER_ID + ") REFERENCES " + TABLE_USERS + "(" + COL_USER_ID + ")"
            + ");";

    // Constructor
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Execute the SQL creation statements to build tables
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_TOOLS);
        db.execSQL(CREATE_TABLE_BOOKINGS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Simple drop strategy for development; rebuilds schemas when version upgrades
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TOOLS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }
    // --- DATABASE OPERATIONS FOR USER MANAGEMENT ---

    /**
     * Inserts a new user record into the database during registration.
     * Automatically assigns the default role as 'User' (can be modified later for Admin).
     */
    public boolean registerUser(String name, String email, String phone, String password, String address) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put(COL_USER_NAME, name);
        contentValues.put(COL_USER_EMAIL, email);
        contentValues.put(COL_USER_PHONE, phone);
        contentValues.put(COL_USER_PASSWORD, password); // In production, hash passwords!
        contentValues.put(COL_USER_ROLE, "User"); // Default registration role
        contentValues.put(COL_USER_ADDRESS, address);

        // insert() returns the row ID of the newly inserted row, or -1 if an error occurred
        long result = db.insert(TABLE_USERS, null, contentValues);
        db.close(); // Always close the database connection when done

        return result != -1;
    }

    /**
     * Checks if a user exists with the matching email and password combination.
     * Returns true if valid credentials are found.
     */
    public boolean checkUserLogin(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();

        // Define columns to return
        String[] columns = { COL_USER_ID };

        // Selection criteria (WHERE clause)
        String selection = COL_USER_EMAIL + " = ?" + " AND " + COL_USER_PASSWORD + " = ?";

        // Arguments to match wildcards (?) in selection
        String[] selectionArgs = { email, password };

        // Run query: SELECT user_id FROM users WHERE email = ? AND password = ?
        Cursor cursor = db.query(
                TABLE_USERS,
                columns,
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        int count = cursor.getCount();
        cursor.close();
        db.close();

        // If count is greater than 0, a matching record was found
        return count > 0;
    }

    /**
     * Optional Utility: Check if an email is already registered.
     * Prevents duplicate accounts.
     */
    public boolean isEmailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = { COL_USER_ID };
        String selection = COL_USER_EMAIL + " = ?";
        String[] selectionArgs = { email };

        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        db.close();

        return count > 0;
    }
    /**
     * Inserts a new tool into the database (Updated with image tracking parameters).
     */
    public boolean addTool(String title, String description, String category, double rentPerDay, String imagePath) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put(COL_TOOL_OWNER_ID, 1);
        contentValues.put(COL_TOOL_TITLE, title);
        contentValues.put(COL_TOOL_DESCRIPTION, description);
        contentValues.put(COL_TOOL_CATEGORY, category);
        contentValues.put(COL_TOOL_RENT_PER_DAY, rentPerDay);
        contentValues.put(COL_TOOL_STATUS, "Available");
        contentValues.put(COL_TOOL_IMAGE, imagePath); // <-- Added this line

        long result = db.insert(TABLE_TOOLS, null, contentValues);
        db.close();

        return result != -1;
    }

    /**
     * Queries the database and returns a Cursor containing all tools listed for rent.
     */
    public Cursor getAllTools() {
        SQLiteDatabase db = this.getReadableDatabase();
        // SELECT * FROM tools ORDER BY tool_id DESC (Newest items first)
        return db.rawQuery("SELECT * FROM " + TABLE_TOOLS + " ORDER BY " + COL_TOOL_ID + " DESC", null);
    }

    /**
     * Deletes a tool record by its ID.
     */
    public boolean deleteTool(int toolId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_TOOLS, COL_TOOL_ID + " = ?", new String[]{String.valueOf(toolId)});
        db.close();
        return result > 0;
    }
}