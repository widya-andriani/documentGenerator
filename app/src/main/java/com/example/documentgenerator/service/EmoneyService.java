package com.example.documentgenerator.service;

import android.os.RemoteException;
import android.util.Log;

import id.co.yokkepaymentservice.aidl.EmoneyLogonFlow;
import id.co.yokkepaymentservice.aidl.EmoneySaleFlow;
import id.co.yokkepaymentservice.aidl.IYokkePaymentAidlInterface;
import id.co.yokkepaymentservice.aidl.model.EmoneyData;

public class EmoneyService extends BaseService{

    private long amount;
    private SaleStatus saleStatus;

    private Runnable onProgress;

    public long getAmount() {
        return amount;
    }

    public EmoneyService setAmount(long amount) {
        this.amount = amount;
        return this;
    }

    public SaleStatus getSaleStatus() {
        return saleStatus;
    }

    public EmoneyService setSaleStatus(SaleStatus saleStatus) {
        this.saleStatus = saleStatus;
        return this;
    }

    public Runnable getOnProgress() {
        return onProgress;
    }

    public EmoneyService setOnProgress(Runnable onProgress) {
        this.onProgress = onProgress;
        return this;
    }

    public interface SaleStatus{
        void run (int status, EmoneyData data, String message);
    }

    @Override
    public void start() {
        callService();
    }

    protected void callService() {
       try {
           IYokkePaymentAidlInterface aidlInterface = getAidlInterface();
           if (aidlInterface != null) {
               aidlInterface.startEmoneyLogon(logonFlow());
           }
       } catch (RemoteException e) {
           e.printStackTrace();
       }
    }

    protected EmoneyLogonFlow logonFlow() {
        return new EmoneyLogonFlow.Stub() {

            @Override
            public void onProcess() throws RemoteException {
                invokeOnProgress();
            }

            @Override
            public void onDone() throws RemoteException {
                invokeSaleStatus(0, null, null);
            }

            @Override
            public void onError(int i, String errorMessage) throws RemoteException {
                showError(errorMessage);
            }
        };
    }

    public void startSaleEmoney() {
        try {
            IYokkePaymentAidlInterface aidlInterface = getAidlInterface();
            if (aidlInterface != null) {
                aidlInterface.startEmoneySale(getAmount(), saleFlow() , true);
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    protected EmoneySaleFlow saleFlow() {
        return new EmoneySaleFlow.Stub() {

            @Override
            public void onProcess() throws RemoteException {
                invokeOnProgress();
            }

            @Override
            public void onError(int i, String errorMessage) throws RemoteException {
                showError(errorMessage);
            }

            @Override
            public void saleOnDone(EmoneyData emoneyData) throws RemoteException {
                Log.d("DEBUG", "\n=========== DEBUG HASIL EMONEY SALE ==============");
                Log.d("DEBUG", "amount : " + emoneyData.getTransactionAmount());
                Log.d("DEBUG", "CARD NUMBER : " + emoneyData.getCardNumber());
                Log.d("DEBUG", "CARD EXPIRED : " + emoneyData.getCardExpiry());
                Log.d("DEBUG", "APPROVAL CODE : " + emoneyData.getApprovalCode());
                Log.d("DEBUG", "transaction date/time : " + emoneyData.getDateTransaction() + "/" + emoneyData.getTimeTransaction());
                Log.d("DEBUG", "EMONEY TC : " + emoneyData.getTc());
                Log.d("DEBUG", "first Balance: " + emoneyData.getFirstBalance());
                Log.d("DEBUG", "last Balance : " + emoneyData.getLastBalance());
                Log.d("DEBUG", "============= E N D ================\n\n");
                invokeSaleStatus(0, emoneyData, null);
            }
        };
    }

    @Override
    protected void showError(String errorMessage) {
        invokeSaleStatus(1, null, errorMessage);
    }
    private void invokeSaleStatus(int status, EmoneyData data, String errorMessage) {
        if (getSaleStatus() != null) {
            runOnUiThread(()->{
                getSaleStatus().run(status, data, errorMessage);
            });
        }
    }

    private void invokeOnProgress() {
        if (getOnProgress() != null) {
            runOnUiThread(()->getOnProgress().run());
        }
    }


}
