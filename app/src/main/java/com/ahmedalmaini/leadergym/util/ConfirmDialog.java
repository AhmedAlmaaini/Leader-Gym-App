package com.ahmedalmaini.leadergym.util;

import android.app.Activity;
import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.ahmedalmaini.leadergym.R;

public final class ConfirmDialog {

    private ConfirmDialog() {
    }

    public static void show(Activity activity, String title, String message,
                            String confirmText, final Runnable onConfirm) {
        View view = LayoutInflater.from(activity).inflate(R.layout.dialog_confirm, null);
        TextView tvTitle = view.findViewById(R.id.tvDialogTitle);
        TextView tvMessage = view.findViewById(R.id.tvDialogMessage);
        Button btnCancel = view.findViewById(R.id.btnDialogCancel);
        Button btnConfirm = view.findViewById(R.id.btnDialogConfirm);
        tvTitle.setText(title);
        tvMessage.setText(message);
        btnConfirm.setText(confirmText);

        final AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(view)
                .create();
        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnConfirm.setOnClickListener(v -> {
            dialog.dismiss();
            if (onConfirm != null) {
                onConfirm.run();
            }
        });
        dialog.show();
    }
}
