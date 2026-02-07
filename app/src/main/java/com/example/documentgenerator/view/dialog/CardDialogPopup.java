package com.example.documentgenerator.view.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.TextView;

import com.example.documentgenerator.R;
import com.google.zxing.common.StringUtils;

import bsh.StringUtil;

public class CardDialogPopup {
    private Dialog dialog;

    public CardDialogPopup(Context context) {
        setupView(context);
    }

   protected void setupView(Context context) {
        setupViewWithCustomMessage(context, null);
   }

    public CardDialogPopup(Context context, String message) {
        setupViewWithCustomMessage(context, message);
    }

    protected void setupViewWithCustomMessage(Context context, String customMessage) {
        dialog = new Dialog(context);
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_card_popup, null);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(view);
        dialog.setCancelable(false);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT,
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }

        if (customMessage != null) ((TextView) dialog.findViewById(R.id.textMessage)).setText(customMessage);
    }

    public void show() {
        if (!dialog.isShowing()) dialog.show();
    }

    public void dismiss() {
        if (dialog.isShowing()) dialog.dismiss();
    }
}
