package com.example.documentgenerator.utils;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.example.documentgenerator.view.dialog.GeneralPopupFragment;
import com.example.documentgenerator.view.dialog.LoadingDialogFragment;
import com.example.documentgenerator.view.dialog.ProgressDialog;

public class DialogUtils {

    public static void showLoading(@NonNull FragmentManager fragmentManager) {
        // Avoid showing duplicate dialogs
        if (fragmentManager.findFragmentByTag(LoadingDialogFragment.TAG) == null) {
            LoadingDialogFragment.newInstance()
                    .show(fragmentManager, LoadingDialogFragment.TAG);
        }
    }

    public static void hideLoading(@NonNull FragmentManager fragmentManager) {
        Fragment dialog = fragmentManager.findFragmentByTag(LoadingDialogFragment.TAG);
        if (dialog instanceof DialogFragment) {
            ((DialogFragment) dialog).dismissAllowingStateLoss();
        }
    }

    public static void generalPopup(@NonNull FragmentManager fragmentManager, String message, boolean isSuccess, Runnable runnable) {
        hideLoading(fragmentManager);
        if (fragmentManager.findFragmentByTag(GeneralPopupFragment.TAG) == null) {
            GeneralPopupFragment generalPopupFragment = new GeneralPopupFragment(message, isSuccess, runnable);
            generalPopupFragment.show(fragmentManager, GeneralPopupFragment.TAG);
        }
    }

    public static void hideGeneralPopup(@NonNull FragmentManager fragmentManager) {
        Fragment dialog = fragmentManager.findFragmentByTag(GeneralPopupFragment.TAG);
        if (dialog instanceof DialogFragment) {
            ((DialogFragment) dialog).dismissAllowingStateLoss();
        }
    }

    public static void onHidePopup(@NonNull FragmentManager fragmentManager) {
        hideGeneralPopup(fragmentManager);
        hideLoading(fragmentManager);
    }

}
