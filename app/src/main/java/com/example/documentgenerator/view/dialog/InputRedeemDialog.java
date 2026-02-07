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
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.documentgenerator.R;

import id.co.yokkepaymentservice.aidl.UserPoint;

public class InputRedeemDialog extends Dialog {
    private Dialog dialog;
    private Button btnNext;
    private UserPoint mPoolPoint;
    private EditText etInputPoint;
    private long maxRedeemLoyalty;
    private Context mContext;

    @SuppressLint("MissingInflatedId")
    public InputRedeemDialog(Context context, String info, UserPoint poolPoint, long maxRedeem) {
        super(context, R.style.AlertDialog);
        dialog = new Dialog(context);
        mPoolPoint = poolPoint;
        mContext = context;

        View view = LayoutInflater.from(context).inflate(R.layout.dialog_input_loyalty, null);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(view);
        dialog.setCancelable(false);

        maxRedeemLoyalty = maxRedeem;

        etInputPoint = view.findViewById(R.id.et_input_poin);
        ((TextView)view.findViewById(R.id.tv_max_poin)).setText(info);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }
        btnNext = view.findViewById(R.id.btn_next);
    }


    public void setOnNextButtonClickListener(Runnable listener) {
        btnNext.setOnClickListener(v -> {
            String poin = etInputPoint.getText().toString();
            if(!poin.isEmpty()) {
                try {
                    long poinInput = Long.parseLong(poin);
                    if(poinInput > maxRedeemLoyalty) {
                        Toast.makeText(mContext, "Poin melebihi batas maximum", Toast.LENGTH_LONG).show();
                    } else {
                        mPoolPoint.input(poinInput);
                    }
                } catch (RemoteException e) {
                    e.printStackTrace();
                }
                listener.run();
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
