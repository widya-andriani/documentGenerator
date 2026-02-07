package com.example.documentgenerator.view.dialog;

import android.app.Dialog;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;

public class LoadingDialogFragment extends DialogFragment {

    public static final String TAG = "LoadingDialog";

    public static LoadingDialogFragment newInstance() {
        LoadingDialogFragment fragment = new LoadingDialogFragment();
        Bundle args = new Bundle();
        args.putString("message", "Loading");
        fragment.setArguments(args);
        fragment.setCancelable(false);
        return fragment;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        ProgressDialog dialog = new ProgressDialog(requireContext(), "Please Wait", "Loading");
        dialog.setCancelable(false);
        return dialog;
    }
}
