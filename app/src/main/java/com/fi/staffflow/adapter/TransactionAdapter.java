package com.fi.staffflow.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.fi.staffflow.R;
import com.fi.staffflow.model.Transaction;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class TransactionAdapter
        extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

    private final List<Transaction> transactionList;


    // =========================================================
    // Constructor
    // =========================================================

    public TransactionAdapter(
            List<Transaction> transactionList
    ) {

        this.transactionList =
                transactionList;
    }


    // =========================================================
    // Create ViewHolder
    // =========================================================

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view =
                LayoutInflater
                        .from(parent.getContext())
                        .inflate(
                                R.layout.item_transaction,
                                parent,
                                false
                        );

        return new TransactionViewHolder(
                view
        );
    }


    // =========================================================
    // Bind ViewHolder
    // =========================================================

    @Override
    public void onBindViewHolder(
            @NonNull TransactionViewHolder holder,
            int position
    ) {

        // -----------------------------------------------------
        // Safety check
        // -----------------------------------------------------

        if (position < 0 ||
                position >= transactionList.size()) {

            return;
        }


        Transaction transaction =
                transactionList.get(
                        position
                );


        // -----------------------------------------------------
        // Safety check for null transaction
        // -----------------------------------------------------

        if (transaction == null) {

            return;
        }


        // =====================================================
        // Get Transaction Data
        // =====================================================

        String type =
                transaction.getType();

        String description =
                transaction.getDescription();

        String createdByName =
                transaction.getCreatedByName();


        // =====================================================
        // Transaction Type
        // =====================================================

        if (type == null ||
                type.trim().isEmpty()) {

            type = "TRANSACTION";

        } else {

            type =
                    type.trim()
                            .toUpperCase(
                                    Locale.US
                            );
        }


        holder.tvTransactionType.setText(
                type
        );


        // =====================================================
        // Transaction Amount
        // =====================================================

        String amountText =
                String.format(
                        Locale.US,
                        "SAR %.2f",
                        transaction.getAmount()
                );


        holder.tvTransactionAmount.setText(
                amountText
        );


        // =====================================================
        // Income / Expense Appearance
        // =====================================================

        if ("INCOME".equals(type)) {

            // -----------------------------------------------
            // Income amount
            // -----------------------------------------------

            holder.tvTransactionAmount.setTextColor(
                    Color.rgb(
                            22,
                            128,
                            60
                    )
            );


            // -----------------------------------------------
            // Income badge text
            // -----------------------------------------------

            holder.tvTransactionType.setTextColor(
                    Color.rgb(
                            22,
                            128,
                            60
                    )
            );


        } else {

            // -----------------------------------------------
            // Expense / Other amount
            // -----------------------------------------------

            holder.tvTransactionAmount.setTextColor(
                    Color.rgb(
                            217,
                            45,
                            32
                    )
            );


            // -----------------------------------------------
            // Expense badge text
            // -----------------------------------------------

            holder.tvTransactionType.setTextColor(
                    Color.rgb(
                            217,
                            45,
                            32
                    )
            );
        }


        // =====================================================
        // Description
        // =====================================================

        if (description == null ||
                description.trim().isEmpty()) {

            holder.tvTransactionDescription.setText(
                    "No description"
            );

        } else {

            holder.tvTransactionDescription.setText(
                    description.trim()
            );
        }


        // =====================================================
        // Created By
        // =====================================================

        if (createdByName == null ||
                createdByName.trim().isEmpty()) {

            createdByName =
                    "Unknown User";
        }


        holder.tvTransactionCreatedBy.setText(
                "Added by: " +
                        createdByName.trim()
        );


        // =====================================================
        // Created Date / Time
        // =====================================================

        long createdAt =
                transaction.getCreatedAt();


        if (createdAt > 0) {

            SimpleDateFormat dateFormat =
                    new SimpleDateFormat(
                            "dd MMM yyyy • hh:mm a",
                            Locale.US
                    );


            dateFormat.setTimeZone(
                    TimeZone.getDefault()
            );


            String formattedDate =
                    dateFormat.format(
                            new Date(createdAt)
                    );


            holder.tvTransactionDate.setText(
                    formattedDate
            );


            holder.tvTransactionDate.setVisibility(
                    View.VISIBLE
            );

        } else {

            holder.tvTransactionDate.setText(
                    "Date not available"
            );


            holder.tvTransactionDate.setVisibility(
                    View.VISIBLE
            );
        }
    }


    // =========================================================
    // Item Count
    // =========================================================

    @Override
    public int getItemCount() {

        if (transactionList == null) {

            return 0;
        }

        return transactionList.size();
    }


    // =========================================================
    // ViewHolder
    // =========================================================

    public static class TransactionViewHolder
            extends RecyclerView.ViewHolder {


        // -----------------------------------------------------
        // Views
        // -----------------------------------------------------

        TextView tvTransactionType;

        TextView tvTransactionAmount;

        TextView tvTransactionDescription;

        TextView tvTransactionCreatedBy;

        TextView tvTransactionDate;


        // =====================================================
        // Constructor
        // =====================================================

        public TransactionViewHolder(
                @NonNull View itemView
        ) {

            super(itemView);


            // -------------------------------------------------
            // Transaction Type
            // -------------------------------------------------

            tvTransactionType =
                    itemView.findViewById(
                            R.id.tvTransactionType
                    );


            // -------------------------------------------------
            // Transaction Amount
            // -------------------------------------------------

            tvTransactionAmount =
                    itemView.findViewById(
                            R.id.tvTransactionAmount
                    );


            // -------------------------------------------------
            // Description
            // -------------------------------------------------

            tvTransactionDescription =
                    itemView.findViewById(
                            R.id.tvTransactionDescription
                    );


            // -------------------------------------------------
            // Created By
            // -------------------------------------------------

            tvTransactionCreatedBy =
                    itemView.findViewById(
                            R.id.tvTransactionCreatedBy
                    );


            // -------------------------------------------------
            // Date
            // -------------------------------------------------

            tvTransactionDate =
                    itemView.findViewById(
                            R.id.tvTransactionDate
                    );
        }
    }
}