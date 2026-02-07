package com.example.documentgenerator.view.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Window;

import androidx.annotation.NonNull;

import com.example.documentgenerator.R;
import com.example.documentgenerator.databinding.DialogInputBinding;

import java.util.Objects;

public class InputValueDialog extends Dialog {

    private DialogInputBinding binding;
    private Confirm actionOk;

    public interface Confirm{
        void run (int status,String value);
    }
    public InputValueDialog(@NonNull Context context, Confirm actionOk) {
        super(context, R.style.PopupDialog);
        this.actionOk = actionOk;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        binding = DialogInputBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());


        Window window = getWindow();
        if (window == null)
            return;

        binding.btnNext.setOnClickListener(view -> {
            String input = Objects.requireNonNull(binding.etInput.getText()).toString();
            if (!TextUtils.isEmpty(input)){
                onConfirm(0, binding.etInput.getText().toString());
            }
        });

        binding.btnCancel.setOnClickListener(view -> {
            onConfirm(1, null);
        });

        getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
    }


    private void onConfirm(int status, String value) {
        dismiss();
        if (actionOk != null) {
            actionOk.run(status, value);
        }
    }

}