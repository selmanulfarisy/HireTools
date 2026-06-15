package com.example.hiretools; // Double check this matches your exact package name

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;

public class AddToolActivity extends AppCompatActivity {

    private TextInputEditText etTitle, etPrice, etDescription, etImagePath;
    private AutoCompleteTextView actvCategory;
    private Button btnSubmitTool, btnSelectImage;
    private DatabaseHelper dbHelper;

    private final ActivityResultLauncher<String[]> mGetContent = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(),
            new ActivityResultCallback<Uri>() {
                @Override
                public void onActivityResult(Uri uri) {
                    if (uri != null) {
                        // Persist permission to access the URI even after reboot
                        getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        etImagePath.setText(uri.toString());
                    }
                }
            });

    // Fixed array list choices for database consistency
    private final String[] categoriesList = {"Drilling", "Power Tools", "Gardening", "Electronics", "Painting", "Automotive"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_tool);

        dbHelper = new DatabaseHelper(this);

        // Bind standard layout input UI handles
        etTitle = findViewById(R.id.etToolTitle);
        etPrice = findViewById(R.id.etToolPrice);
        etDescription = findViewById(R.id.etToolDescription);
        etImagePath = findViewById(R.id.etToolImagePath);
        btnSubmitTool = findViewById(R.id.btnSubmitTool);
        btnSelectImage = findViewById(R.id.btnSelectImage);

        // Bind and populate the category dropdown view
        actvCategory = findViewById(R.id.actvCategory);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, categoriesList);
        actvCategory.setAdapter(adapter);

        // Click selector for adding images from gallery
        btnSelectImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mGetContent.launch(new String[]{"image/*"});
            }
        });

        btnSubmitTool.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveToolToDatabase();
            }
        });
    }

    private void saveToolToDatabase() {
        String title = etTitle.getText().toString().trim();
        String category = actvCategory.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String imagePath = etImagePath.getText().toString().trim();

        // Validation Checkpoints
        if (TextUtils.isEmpty(title)) {
            etTitle.setError("Title is required");
            return;
        }
        if (TextUtils.isEmpty(category)) {
            actvCategory.setError("Please select a category");
            return;
        }
        if (TextUtils.isEmpty(priceStr)) {
            etPrice.setError("Price is required");
            return;
        }
        if (TextUtils.isEmpty(description)) {
            etDescription.setError("Description is required");
            return;
        }

        double price = Double.parseDouble(priceStr);

        // Save execution block passing the updated parameter string
        boolean success = dbHelper.addTool(title, description, category, price, imagePath);

        if (success) {
            Toast.makeText(this, "Asset listed successfully!", Toast.LENGTH_LONG).show();
            finish(); // Close activity and return to Dashboard
        } else {
            Toast.makeText(this, "Failed to list item record. Try again.", Toast.LENGTH_SHORT).show();
        }
    }
}