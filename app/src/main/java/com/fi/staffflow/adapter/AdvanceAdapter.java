package com.fi.staffflow.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.fi.staffflow.R;
import com.fi.staffflow.model.Advance;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class AdvanceAdapter
        extends RecyclerView.Adapter<AdvanceAdapter.AdvanceViewHolder> {

    private final List<Advance> advanceList;

    public AdvanceAdapter(List<Advance> advanceList) {
        this.advanceList = advanceList;
    }

    @NonNull
    @Override
    public AdvanceViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view =
                LayoutInflater.from(parent.getContext())
                        .inflate(
                                R.layout.item_advance,
                                parent,
                                false
                        );

        return new AdvanceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull AdvanceViewHolder holder,
            int position
    ) {

        Advance advance =
                advanceList.get(position);

        String name =
                advance.getName();

        String iqama =
                advance.getIqama();

        String note =
                advance.getNote();

        String createdByName =
                advance.getCreatedByName();


        // =========================================
        // Name
        // =========================================

        if (name == null ||
                name.trim().isEmpty()) {

            name = "Unknown";
        }

        holder.tvAdvanceName.setText(
                name
        );


        // =========================================
        // Iqama
        // =========================================

        if (iqama == null ||
                iqama.trim().isEmpty()) {

            iqama = "N/A";
        }

        holder.tvAdvanceIqama.setText(
                "Iqama: " + iqama
        );


        // =========================================
        // Amount
        // =========================================

        holder.tvAdvanceAmount.setText(
                String.format(
                        Locale.US,
                        "SAR %.2f",
                        advance.getAmount()
                )
        );


        // =========================================
        // Note
        // =========================================

        if (note == null ||
                note.trim().isEmpty()) {

            note = "No note";
        }

        holder.tvAdvanceNote.setText(
                note
        );


        // =========================================
        // Created By
        // =========================================

        if (createdByName == null ||
                createdByName.trim().isEmpty()) {

            createdByName =
                    "Unknown User";
        }

        holder.tvAdvanceCreatedBy.setText(
                "Added by: " + createdByName
        );


        // =========================================
        // Created Date / Time
        // =========================================

        long createdAt =
                advance.getCreatedAt();

        if (createdAt > 0) {

            SimpleDateFormat dateFormat =
                    new SimpleDateFormat(
                            "dd MMM yyyy • hh:mm a",
                            Locale.US
                    );

            dateFormat.setTimeZone(
                    TimeZone.getDefault()
            );

            holder.tvAdvanceDate.setText(
                    dateFormat.format(
                            new Date(createdAt)
                    )
            );

            holder.tvAdvanceDate.setVisibility(
                    View.VISIBLE
            );

        } else {

            holder.tvAdvanceDate.setText(
                    "Date not available"
            );

            holder.tvAdvanceDate.setVisibility(
                    View.VISIBLE
            );
        }
    }


    @Override
    public int getItemCount() {

        return advanceList.size();
    }


    // =========================================================
    // ViewHolder
    // =========================================================

    public static class AdvanceViewHolder
            extends RecyclerView.ViewHolder {

        TextView tvAdvanceName;
        TextView tvAdvanceIqama;
        TextView tvAdvanceAmount;
        TextView tvAdvanceNote;
        TextView tvAdvanceCreatedBy;
        TextView tvAdvanceDate;


        public AdvanceViewHolder(
                @NonNull View itemView
        ) {

            super(itemView);


            tvAdvanceName =
                    itemView.findViewById(
                            R.id.tvAdvanceName
                    );


            tvAdvanceIqama =
                    itemView.findViewById(
                            R.id.tvAdvanceIqama
                    );


            tvAdvanceAmount =
                    itemView.findViewById(
                            R.id.tvAdvanceAmount
                    );


            tvAdvanceNote =
                    itemView.findViewById(
                            R.id.tvAdvanceNote
                    );


            tvAdvanceCreatedBy =
                    itemView.findViewById(
                            R.id.tvAdvanceCreatedBy
                    );


            tvAdvanceDate =
                    itemView.findViewById(
                            R.id.tvAdvanceDate
                    );
        }
    }
}