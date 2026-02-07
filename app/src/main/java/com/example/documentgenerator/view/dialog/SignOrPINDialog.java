package com.example.documentgenerator.view.dialog;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.RemoteException;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;

import com.example.documentgenerator.R;

import id.co.yokkepaymentservice.aidl.ConfirmationStatus;

public class SignOrPINDialog extends Dialog {

    private Dialog dialog;

    @SuppressLint("MissingInflatedId")
    public SignOrPINDialog(Context context, ConfirmationStatus confirmation) {
        super(context, R.style.AlertDialog);
        dialog = new Dialog(context);

        View view = LayoutInflater.from(context).inflate(R.layout.dialog_sign_or_pin, null);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(view);
        dialog.setCancelable(false);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }

        Button btnSign = view.findViewById(R.id.btn_sign);
        Button btnPin = view.findViewById(R.id.btn_pin);

        btnSign.setOnClickListener(l -> {
            try {
                confirmation.reject();
                dialog.dismiss();
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        });

        btnPin.setOnClickListener(l -> {
            try {
                confirmation.accept();
                dialog.dismiss();
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        });
    }

    public void show() {
        if (!dialog.isShowing()) dialog.show();
    }

    public void dismiss() {
        if (dialog.isShowing()) dialog.dismiss();
    }
}
