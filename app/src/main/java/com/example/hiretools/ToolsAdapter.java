package com.example.hiretools; // Ensure this matches your package structure

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.io.InputStream;

public class ToolsAdapter extends RecyclerView.Adapter<ToolsAdapter.ToolViewHolder> {

    private Cursor mCursor;
    private OnToolDeleteListener mListener;

    public interface OnToolDeleteListener {
        void onDeleteClick(int toolId);
    }

    public ToolsAdapter(Cursor cursor, OnToolDeleteListener listener) {
        this.mCursor = cursor;
        this.mListener = listener;
    }

    @NonNull
    @Override
    public ToolViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_tool, parent, false);
        return new ToolViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ToolViewHolder holder, int position) {
        if (!mCursor.moveToPosition(position)) {
            return;
        }

        Context context = holder.itemView.getContext();

        // Extract attributes out of SQLite Cursor records
        final int toolId = mCursor.getInt(mCursor.getColumnIndexOrThrow(DatabaseHelper.COL_TOOL_ID));
        String title = mCursor.getString(mCursor.getColumnIndexOrThrow(DatabaseHelper.COL_TOOL_TITLE));
        String category = mCursor.getString(mCursor.getColumnIndexOrThrow(DatabaseHelper.COL_TOOL_CATEGORY));
        String description = mCursor.getString(mCursor.getColumnIndexOrThrow(DatabaseHelper.COL_TOOL_DESCRIPTION));
        double price = mCursor.getDouble(mCursor.getColumnIndexOrThrow(DatabaseHelper.COL_TOOL_RENT_PER_DAY));
        String imageName = mCursor.getString(mCursor.getColumnIndexOrThrow(DatabaseHelper.COL_TOOL_IMAGE));

        // Bind standard text details
        holder.tvTitle.setText(title);
        holder.tvCategory.setText(category);
        holder.tvDescription.setText(description);
        holder.tvPrice.setText("₹" + String.format("%.2f", price) + "/day");

        // Handle Image Loading (Resource ID or Content URI)
        if (imageName != null && (imageName.startsWith("content://") || imageName.startsWith("file://"))) {
            try {
                Uri imageUri = Uri.parse(imageName);
                holder.ivTool.setImageURI(imageUri);
            } catch (Exception e) {
                holder.ivTool.setImageResource(android.R.drawable.ic_menu_report_image);
            }
        } else {
            // Dynamic drawable resource mapping lookup
            String resourceName = imageName;
            if (resourceName != null && resourceName.contains(".")) {
                // Strip extensions out of string references (e.g., "drill.png" -> "drill")
                resourceName = resourceName.substring(0, resourceName.lastIndexOf("."));
            }

            int imageResId = (resourceName != null) ? context.getResources().getIdentifier(resourceName, "drawable", context.getPackageName()) : 0;

            if (imageResId != 0) {
                holder.ivTool.setImageResource(imageResId);
            } else {
                // Fallback resource assignment if asset lookup misses target strings
                holder.ivTool.setImageResource(android.R.drawable.ic_menu_report_image);
            }
        }

        holder.btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mListener != null) {
                    mListener.onDeleteClick(toolId);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return (mCursor != null) ? mCursor.getCount() : 0;
    }

    public void swapCursor(Cursor newCursor) {
        if (mCursor != null) {
            mCursor.close();
        }
        mCursor = newCursor;
        if (newCursor != null) {
            notifyDataSetChanged();
        }
    }

    static class ToolViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvCategory, tvDescription, tvPrice;
        ImageView ivTool; // Added reference holder handler variable mappings
        ImageButton btnDelete;

        public ToolViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvItemTitle);
            tvCategory = itemView.findViewById(R.id.tvItemCategory);
            tvDescription = itemView.findViewById(R.id.tvItemDescription);
            tvPrice = itemView.findViewById(R.id.tvItemPrice);
            ivTool = itemView.findViewById(R.id.ivToolImage);
            btnDelete = itemView.findViewById(R.id.btnDeleteTool);
        }
    }
}