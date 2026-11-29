package com.kedua.litera.util;

import android.content.Context;
import android.content.Intent;
import android.provider.Settings;
import android.view.LayoutInflater;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.kedua.litera.databinding.DialogNoInternetBinding;

public class NetworkDialogHelper {

    public interface OnOfflineClickListener {
        void onReadOfflineClick();
    }

    private static AlertDialog activeDialog;

    public static synchronized void showNoInternetDialog(Context context, OnOfflineClickListener offlineListener) {
        if (context == null) return;

        // Prevent showing duplicate stacked dialogs if one is already showing
        if (activeDialog != null && activeDialog.isShowing()) {
            return;
        }

        DialogNoInternetBinding dialogBinding = DialogNoInternetBinding.inflate(LayoutInflater.from(context));
        activeDialog = new MaterialAlertDialogBuilder(context)
                .setView(dialogBinding.getRoot())
                .setCancelable(true)
                .setOnDismissListener(d -> activeDialog = null)
                .create();

        // 1. Open Wireless / Wi-Fi Connection Settings
        dialogBinding.btnOpenSettings.setOnClickListener(v -> {
            if (activeDialog != null) {
                activeDialog.dismiss();
                activeDialog = null;
            }
            try {
                Intent intent = new Intent(Settings.ACTION_WIFI_SETTINGS);
                context.startActivity(intent);
            } catch (Exception e) {
                try {
                    Intent intent = new Intent(Settings.ACTION_WIRELESS_SETTINGS);
                    context.startActivity(intent);
                } catch (Exception ex) {
                    Intent intent = new Intent(Settings.ACTION_SETTINGS);
                    context.startActivity(intent);
                }
            }
        });

        // 2. Read Offline Action
        dialogBinding.btnReadOffline.setOnClickListener(v -> {
            if (activeDialog != null) {
                activeDialog.dismiss();
                activeDialog = null;
            }
            if (offlineListener != null) {
                offlineListener.onReadOfflineClick();
            }
        });

        activeDialog.show();
    }
}
