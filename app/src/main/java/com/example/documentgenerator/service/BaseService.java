package com.example.documentgenerator.service;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.example.documentgenerator.utils.PertaminaFactory;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;

import id.co.yokkepaymentservice.aidl.IYokkePaymentAidlInterface;

public abstract class BaseService {
    private IYokkePaymentAidlInterface aidlInterface;
    private static final ThreadPoolExecutor threadPool = (ThreadPoolExecutor) Executors.newCachedThreadPool();

    public abstract void start();

    private Context context;
    private Runnable onCloseActivity;
    private Runnable onSending;
    private Runnable onReceiving;
    private OnError onError;

    public interface OnError {
        void run(String errorMessage);
    }

    private Context getContext() {
        return context;
    }

    public BaseService setContext(Context context) {
        this.context = context;
        return this;
    }

    private Runnable getOnCloseActivity() {
        return onCloseActivity;
    }

    public BaseService setOnCloseActivity(Runnable onCloseActivity) {
        this.onCloseActivity = onCloseActivity;
        return this;
    }

    public IYokkePaymentAidlInterface getAidlInterface() {
        return aidlInterface;
    }

    public BaseService setAidlInterface(IYokkePaymentAidlInterface aidlInterface) {
        this.aidlInterface = aidlInterface;
        return this;
    }

    public Runnable getOnSending() {
        return onSending;
    }

    public BaseService setOnSending(Runnable onSending) {
        this.onSending = onSending;
        return this;
    }

    public Runnable getOnReceiving() {
        return onReceiving;
    }

    public BaseService setOnReceiving(Runnable onReceiving) {
        this.onReceiving = onReceiving;
        return this;
    }

    public OnError getOnError() {
        return onError;
    }

    public BaseService setOnError(OnError onError) {
        this.onError = onError;
        return this;
    }

    public PertaminaFactory factory() {
        return PertaminaFactory.getInstance();
    }

    /**
     * shortcut to get object
     */
    public Object getObject(String objectName)  {
        Object result = null;
        try {
            result = factory().get(objectName);
        } catch (Exception e) {
            Log.e("ERROR", "error get Object : " + objectName);
            showErrorDialog(e);
        }
        return result;
    }

    protected void showErrorDialog(Exception exception) {
        Log.e("Exception", exception.getMessage());
        new MaterialAlertDialogBuilder(getContext())
                .setTitle("Error")
                .setMessage(exception.getMessage()) // Display the exception message
                .setNegativeButton("Dismiss", (dialog, which) -> {
                    dialog.dismiss();
                    closeActivity();
                }) // Dismiss button
                .show();
    }

    protected void closeActivity() {
        Runnable event = getOnCloseActivity();
        if(event != null) {
            runOnUiThread(event);
        }
    }

    public static boolean inUIThread() {
        return Looper.myLooper() == Looper.getMainLooper();
    }

    public void runOnUiThread(Runnable callback) {
        if (callback == null)
            return;
        if (inUIThread()) {
            callback.run();
        } else {
            try {
                new Handler(Looper.getMainLooper()).post(callback);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    protected void showError(String errorMessage) {
        OnError callback = getOnError();
        if(callback != null) {
            runOnUiThread(() -> callback.run(errorMessage));
        }
    }

    protected void onLoading(boolean isSending) {
        Runnable event = isSending ? getOnSending() : getOnReceiving();
        if(event != null) {
            runOnUiThread(event);
        }
    }


    public static void runOnBackground(Runnable callback) {
        if (callback == null)
            return;
        threadPool.execute(callback);
    }
}
