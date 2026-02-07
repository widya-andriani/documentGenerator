package com.example.documentgenerator.view.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.Window;

import androidx.annotation.NonNull;

import com.example.documentgenerator.R;
import com.example.documentgenerator.databinding.DialogPertaminaBinding;

public class PertaminaDialog extends Dialog {

    private DialogPertaminaBinding binding;
    private String message;
    private boolean isSuccess;
    private Runnable onDone;

    public PertaminaDialog(@NonNull Context context, String message, boolean isSuccess, Runnable runnable) {
        super(context, R.style.PopupDialog);
        this.message = message;
        this.isSuccess = isSuccess;
        this.onDone = runnable;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        binding = DialogPertaminaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Window window = getWindow();
        if (window == null)
            return;

        if (isSuccess) {
            binding.ivLogoSuccess.setVisibility(View.VISIBLE);
        } else {
            binding.ivLogoWarning.setVisibility(View.VISIBLE);
        }
        binding.tvMessage.setText(message);

        binding.btnConfirm.setOnClickListener(view -> {
            onConfirm();
        });
        getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
    }


    private void onConfirm() {
        dismiss();
        if (onDone != null) {
            onDone.run();
        }
    }
}