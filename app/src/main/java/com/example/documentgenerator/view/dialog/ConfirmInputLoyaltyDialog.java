package com.example.documentgenerator.view.dialog;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.documentgenerator.R;

public class ConfirmInputLoyaltyDialog extends Dialog {
    private Dialog dialog;
    private LinearLayout btnNext;
    private EditText etNominal, etRedeem;
    private TextView tvFinalAmount;

    @SuppressLint("MissingInflatedId")
    public ConfirmInputLoyaltyDialog(Context context, String transactionAmount, String redeemAmount, String adjustAmount) {
        super(context, R.style.AlertDialog);
        dialog = new Dialog(context);

        View view = LayoutInflater.from(context).inflate(R.layout.dialog_confirm_loyalty_input, null);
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

        etNominal = view.findViewById(R.id.et_nominal);
        etRedeem = view.findViewById(R.id.et_redeem);
        tvFinalAmount = view.findViewById(R.id.tv_final_amount);

        etNominal.setText(transactionAmount);
        etRedeem.setText(redeemAmount);
        tvFinalAmount.setText(adjustAmount);
        btnNext = view.findViewById(R.id.btn_next);
    }


    public void setOnNextButtonClickListener(View.OnClickListener listener) {
        btnNext.setOnClickListener(listener);
    }

    public void show() {
        if (!dialog.isShowing()) dialog.show();
    }

    public void dismiss() {
        if (dialog.isShowing()) dialog.dismiss();
    }
}
