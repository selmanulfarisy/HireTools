package com.example.hiretools; // Change to match your actual package name

import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity implements ToolsAdapter.OnToolDeleteListener {

    private RecyclerView rvTools;
    private FloatingActionButton fabAddTool;
    private DatabaseHelper dbHelper;
    private ToolsAdapter toolsAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize dependencies
        dbHelper = new DatabaseHelper(this);

        // Find views
        rvTools = findViewById(R.id.rvTools);
        fabAddTool = findViewById(R.id.fabAddTool);

        // Configure RecyclerView structural layout model
        rvTools.setLayoutManager(new LinearLayoutManager(this));

        // Load data array directly out of SQLite engine
        Cursor cursor = dbHelper.getAllTools();
        toolsAdapter = new ToolsAdapter(cursor, this);
        rvTools.setAdapter(toolsAdapter);

        // Floating action click routes directly forward to the posting screen
        fabAddTool.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, AddToolActivity.class);
                startActivity(intent);
            }
        });
    }

    /**
     * Triggers when returning back to this dashboard view state.
     * Refreshes query cursors so newly posted assets instantly populate.
     */
    @Override
    protected void onResume() {
        super.onResume();
        if (toolsAdapter != null && dbHelper != null) {
            Cursor freshCursor = dbHelper.getAllTools();
            toolsAdapter.swapCursor(freshCursor);
        }
    }

    @Override
    public void onDeleteClick(final int toolId) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Tool")
                .setMessage("Are you sure you want to delete this tool?")
                .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        boolean deleted = dbHelper.deleteTool(toolId);
                        if (deleted) {
                            Toast.makeText(MainActivity.this, "Tool deleted", Toast.LENGTH_SHORT).show();
                            // Refresh the list
                            Cursor freshCursor = dbHelper.getAllTools();
                            toolsAdapter.swapCursor(freshCursor);
                        } else {
                            Toast.makeText(MainActivity.this, "Failed to delete tool", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}