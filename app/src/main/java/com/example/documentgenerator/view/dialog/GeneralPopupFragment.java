package com.example.documentgenerator.view.dialog;

import android.app.Dialog;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;

public class GeneralPopupFragment extends DialogFragment {

    private String message;
    private boolean isSuccess;
    private Runnable runnable;
    public static final String TAG = "generalPopUp";

    public GeneralPopupFragment(String message, boolean isSuccess, Runnable runnable) {
        this.isSuccess = isSuccess;
        this.message = message;
        this.runnable = runnable;
        setCancelable(false);
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        PertaminaDialog dialog = new PertaminaDialog(requireContext(), message, isSuccess, this::invokeDone);
        dialog.setCancelable(false);
        return dialog;
    }

    private void invokeDone() {
        if (runnable != null) {
            runnable.run();
        }
    }

}
