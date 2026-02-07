package com.example.documentgenerator.service;

import android.os.RemoteException;

import id.co.yokkepaymentservice.aidl.IYokkePaymentAidlInterface;
import id.co.yokkepaymentservice.aidl.OTAFlow;

public class OTAService extends BaseService {


    private Runnable onProgress;
    private StatusOta statusOta;
    public interface StatusOta{
        void run(int code, String message);
    }
    @Override
    public void start() {
        callService();
    }

    private void callService() {
        IYokkePaymentAidlInterface aidlInterface = getAidlInterface();
        if (aidlInterface != null) {
            try {
                aidlInterface.startOTA(new OTAFlow.Stub() {
                    @Override
                    public void onProcess() throws RemoteException {
                        invokeOnProgress();
                    }

                    @Override
                    public void onError(int errorCode, String errorMessage) throws RemoteException {
                        invokeStatus(errorCode, errorMessage);
                    }

                });

            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
    }

    private void invokeOnProgress() {
        if (getOnProgress() != null) {
            runOnUiThread(()->getOnProgress().run());
        }
    }

    private void invokeStatus(int errorCode, String  errorMessage) {
        if (getStatusOta() != null) {
            runOnUiThread(()->getStatusOta().run(errorCode, errorMessage));
        }
    }

    public Runnable getOnProgress() {
        return onProgress;
    }

    public OTAService setOnProgress(Runnable onProgress) {
        this.onProgress = onProgress;
        return this;
    }

    public StatusOta getStatusOta() {
        return statusOta;
    }

    public OTAService setStatusOta(StatusOta statusOta) {
        this.statusOta = statusOta;
        return this;
    }
}
