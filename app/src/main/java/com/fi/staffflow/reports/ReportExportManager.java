package com.fi.staffflow.reports;

import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class ReportExportManager {

    private final Context context;

    public ReportExportManager(Context context) {
        this.context = context;
    }

    // =========================================================
    // Generate PDF
    // =========================================================

    public File generatePdf(
            int totalProjects,
            double totalBalance,
            double totalIncome,
            double totalExpense,
            double netMovement,
            int totalStaff,
            int activeStaff,
            int inactiveStaff
    ) throws Exception {

        File directory =
                new File(
                        context.getCacheDir(),
                        "reports"
                );

        if (!directory.exists()) {
            directory.mkdirs();
        }

        File file =
                new File(
                        directory,
                        "StaffFlow_Report.pdf"
                );

        PdfDocument document =
                new PdfDocument();

        PdfDocument.PageInfo pageInfo =
                new PdfDocument.PageInfo.Builder(
                        595,
                        842,
                        1
                ).create();

        PdfDocument.Page page =
                document.startPage(
                        pageInfo
                );

        Canvas canvas =
                page.getCanvas();

        Paint titlePaint =
                new Paint();

        titlePaint.setTextSize(28);
        titlePaint.setFakeBoldText(true);

        Paint headingPaint =
                new Paint();

        headingPaint.setTextSize(18);
        headingPaint.setFakeBoldText(true);

        Paint textPaint =
                new Paint();

        textPaint.setTextSize(14);

        int x = 40;
        int y = 60;

        canvas.drawText(
                "StaffFlow Report",
                x,
                y,
                titlePaint
        );

        y += 50;

        // =====================================================
        // Projects
        // =====================================================

        canvas.drawText(
                "Projects",
                x,
                y,
                headingPaint
        );

        y += 30;

        canvas.drawText(
                "Total Projects: "
                        + totalProjects,
                x,
                y,
                textPaint
        );

        y += 24;

        canvas.drawText(
                "Total Balance: "
                        + formatAmount(totalBalance),
                x,
                y,
                textPaint
        );

        y += 45;


        // =====================================================
        // Transactions
        // =====================================================

        canvas.drawText(
                "Transactions",
                x,
                y,
                headingPaint
        );

        y += 30;

        canvas.drawText(
                "Total Income: "
                        + formatAmount(totalIncome),
                x,
                y,
                textPaint
        );

        y += 24;

        canvas.drawText(
                "Total Expense: "
                        + formatAmount(totalExpense),
                x,
                y,
                textPaint
        );

        y += 24;

        canvas.drawText(
                "Net Movement: "
                        + formatAmount(netMovement),
                x,
                y,
                textPaint
        );

        y += 45;


        // =====================================================
        // Staff
        // =====================================================

        canvas.drawText(
                "Staff",
                x,
                y,
                headingPaint
        );

        y += 30;

        canvas.drawText(
                "Total Staff: "
                        + totalStaff,
                x,
                y,
                textPaint
        );

        y += 24;

        canvas.drawText(
                "Active Staff: "
                        + activeStaff,
                x,
                y,
                textPaint
        );

        y += 24;

        canvas.drawText(
                "Inactive Staff: "
                        + inactiveStaff,
                x,
                y,
                textPaint
        );

        y += 50;

        canvas.drawText(
                "Generated by StaffFlow",
                x,
                y,
                textPaint
        );

        document.finishPage(page);

        FileOutputStream outputStream =
                new FileOutputStream(file);

        document.writeTo(
                outputStream
        );

        outputStream.close();

        document.close();

        return file;
    }


    // =========================================================
    // Generate CSV
    // =========================================================

    public File generateCsv(
            int totalProjects,
            double totalBalance,
            double totalIncome,
            double totalExpense,
            double netMovement,
            int totalStaff,
            int activeStaff,
            int inactiveStaff
    ) throws Exception {

        File directory =
                new File(
                        context.getCacheDir(),
                        "reports"
                );

        if (!directory.exists()) {
            directory.mkdirs();
        }

        File file =
                new File(
                        directory,
                        "StaffFlow_Report.csv"
                );

        PrintWriter writer =
                new PrintWriter(
                        new OutputStreamWriter(
                                new FileOutputStream(file),
                                StandardCharsets.UTF_8
                        )
                );

        writer.println(
                "StaffFlow Report"
        );

        writer.println();

        writer.println(
                "Category,Metric,Value"
        );

        writer.println(
                "Projects,Total Projects,"
                        + totalProjects
        );

        writer.println(
                "Projects,Total Balance,"
                        + csvAmount(totalBalance)
        );

        writer.println(
                "Transactions,Total Income,"
                        + csvAmount(totalIncome)
        );

        writer.println(
                "Transactions,Total Expense,"
                        + csvAmount(totalExpense)
        );

        writer.println(
                "Transactions,Net Movement,"
                        + csvAmount(netMovement)
        );

        writer.println(
                "Staff,Total Staff,"
                        + totalStaff
        );

        writer.println(
                "Staff,Active Staff,"
                        + activeStaff
        );

        writer.println(
                "Staff,Inactive Staff,"
                        + inactiveStaff
        );

        writer.flush();
        writer.close();

        return file;
    }


    // =========================================================
    // Share PDF
    // =========================================================

    public void sharePdf(
            File file
    ) {

        shareFile(
                file,
                "application/pdf",
                "Share StaffFlow PDF Report"
        );
    }


    // =========================================================
    // Share CSV
    // =========================================================

    public void shareCsv(
            File file
    ) {

        shareFile(
                file,
                "text/csv",
                "Share StaffFlow Excel Report"
        );
    }


    // =========================================================
    // Generic Share
    // =========================================================

    private void shareFile(
            File file,
            String mimeType,
            String chooserTitle
    ) {

        Uri uri =
                FileProvider.getUriForFile(
                        context,
                        "com.fi.staffflow.fileprovider",
                        file
                );

        Intent intent =
                new Intent(
                        Intent.ACTION_SEND
                );

        intent.setType(
                mimeType
        );

        intent.putExtra(
                Intent.EXTRA_STREAM,
                uri
        );

        intent.addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION
        );

        context.startActivity(
                Intent.createChooser(
                        intent,
                        chooserTitle
                )
        );
    }


    // =========================================================
    // Format Amount
    // =========================================================

    private String formatAmount(
            double amount
    ) {

        return String.format(
                Locale.US,
                "SAR %.2f",
                amount
        );
    }


    private String csvAmount(
            double amount
    ) {

        return String.format(
                Locale.US,
                "%.2f",
                amount
        );
    }
}