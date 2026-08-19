package com.fi.staffflow.adapter;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.fi.staffflow.R;
import com.fi.staffflow.model.User;
import com.fi.staffflow.staff.StaffDetailsActivity;

import java.util.List;

public class StaffAdapter
        extends RecyclerView.Adapter<StaffAdapter.StaffViewHolder> {

    private final List<User> staffList;


    // =========================================================
    // Constructor
    // =========================================================

    public StaffAdapter(
            List<User> staffList
    ) {

        this.staffList = staffList;
    }


    // =========================================================
    // Create ViewHolder
    // =========================================================

    @NonNull
    @Override
    public StaffViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view =
                LayoutInflater.from(
                        parent.getContext()
                ).inflate(
                        R.layout.item_staff,
                        parent,
                        false
                );


        return new StaffViewHolder(
                view
        );
    }


    // =========================================================
    // Bind ViewHolder
    // =========================================================

    @Override
    public void onBindViewHolder(
            @NonNull StaffViewHolder holder,
            int position
    ) {

        User staff =
                staffList.get(position);


        if (staff == null) {
            return;
        }


        // =====================================================
        // Staff Name
        // =====================================================

        String name =
                staff.getName();


        if (name == null ||
                name.trim().isEmpty()) {

            name =
                    "Unknown Staff";
        }


        // =====================================================
        // Staff Email
        // =====================================================

        String email =
                staff.getEmail();


        if (email == null ||
                email.trim().isEmpty()) {

            email =
                    "No email";
        }


        // =====================================================
        // Staff Role
        // =====================================================

        String role =
                staff.getRole();


        if (role == null ||
                role.trim().isEmpty()) {

            role =
                    "STAFF";
        }


        role =
                role.toUpperCase();


        // =====================================================
        // Set Basic Information
        // =====================================================

        holder.tvStaffName.setText(
                name
        );


        holder.tvStaffEmail.setText(
                email
        );


        holder.tvStaffRole.setText(
                role
        );


        // =====================================================
        // Avatar
        // =====================================================

        String firstLetter =
                name.substring(
                        0,
                        1
                ).toUpperCase();


        holder.tvStaffAvatar.setText(
                firstLetter
        );


        // =====================================================
        // Active / Inactive Status
        // =====================================================

        if (staff.isActive()) {

            holder.tvStaffStatus.setText(
                    "Active"
            );


            holder.tvStaffStatus.setTextColor(
                    0xFF16803C
            );


            holder.tvStaffStatus.setBackgroundColor(
                    0xFFE8F7EE
            );

        } else {

            holder.tvStaffStatus.setText(
                    "Inactive"
            );


            holder.tvStaffStatus.setTextColor(
                    0xFFD92D20
            );


            holder.tvStaffStatus.setBackgroundColor(
                    0xFFFDECEC
            );
        }


        // =====================================================
        // Open Staff Details
        // =====================================================

        holder.itemView.setOnClickListener(
                v -> {

                    String staffId =
                            staff.getUserId();


                    if (staffId == null ||
                            staffId.trim().isEmpty()) {

                        return;
                    }


                    Intent intent =
                            new Intent(
                                    v.getContext(),
                                    StaffDetailsActivity.class
                            );


                    intent.putExtra(
                            StaffDetailsActivity.EXTRA_STAFF_ID,
                            staffId
                    );


                    v.getContext().startActivity(
                            intent
                    );
                }
        );
    }


    // =========================================================
    // Item Count
    // =========================================================

    @Override
    public int getItemCount() {

        return staffList.size();
    }


    // =========================================================
    // ViewHolder
    // =========================================================

    public static class StaffViewHolder
            extends RecyclerView.ViewHolder {

        TextView tvStaffAvatar;

        TextView tvStaffName;

        TextView tvStaffEmail;

        TextView tvStaffRole;

        TextView tvStaffStatus;


        public StaffViewHolder(
                @NonNull View itemView
        ) {

            super(itemView);


            tvStaffAvatar =
                    itemView.findViewById(
                            R.id.tvStaffAvatar
                    );


            tvStaffName =
                    itemView.findViewById(
                            R.id.tvStaffName
                    );


            tvStaffEmail =
                    itemView.findViewById(
                            R.id.tvStaffEmail
                    );


            tvStaffRole =
                    itemView.findViewById(
                            R.id.tvStaffRole
                    );


            tvStaffStatus =
                    itemView.findViewById(
                            R.id.tvStaffStatus
                    );
        }
    }
}