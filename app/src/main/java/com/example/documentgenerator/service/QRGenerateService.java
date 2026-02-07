package com.example.documentgenerator.service;

import android.os.RemoteException;
import android.util.Log;

import id.co.yokkepaymentservice.aidl.IYokkePaymentAidlInterface;
import id.co.yokkepaymentservice.aidl.QRGenerateTransactionFlow;
import id.co.yokkepaymentservice.aidl.QRInquiryTimerFlow;
import id.co.yokkepaymentservice.aidl.QRInquiryTransactionFlow;
import id.co.yokkepaymentservice.aidl.model.QrGenerateData;
import id.co.yokkepaymentservice.aidl.model.QrInquiryData;

public class QRGenerateService extends BaseService{

    private OnDoneGenerateQR onDoneGenerateQR;
    private OnDoneInquiryQR onDoneInquiryQR;
    private long amount;

    private Runnable onProcess;

    public interface OnDoneGenerateQR {
        void run(QrGenerateData qrGenerateData);
    }

    public interface OnDoneInquiryQR {
        void run(QrInquiryData qrInquiryData);
    }

    public OnDoneGenerateQR getOnDoneGenerateQR() {
        return onDoneGenerateQR;
    }

    public QRGenerateService setOnDoneGenerateQR(OnDoneGenerateQR onDoneGenerateQR) {
        this.onDoneGenerateQR = onDoneGenerateQR;
        return this;
    }

    public OnDoneInquiryQR getOnDoneInquiryQR() {
        return onDoneInquiryQR;
    }

    public QRGenerateService setOnDoneInquiryQR(OnDoneInquiryQR onDoneInquiryQR) {
        this.onDoneInquiryQR = onDoneInquiryQR;
        return this;
    }

    public Runnable getOnProcess() {
        return onProcess;
    }

    public QRGenerateService setOnProcess(Runnable onProcess) {
        this.onProcess = onProcess;
        return this;
    }

    public long getAmount() {
        return amount;
    }

    public QRGenerateService setAmount(long amount) {
        this.amount = amount;
        return this;
    }

    @Override
    public void start() {
        callService();
    }

    protected void callService() {
        IYokkePaymentAidlInterface aidlInterface = getAidlInterface();
        if (aidlInterface != null) {
            try {
                aidlInterface.startQrPayment(getAmount(), qrGenerateTransactionFlow(), qrInquiryTimerFlow(), true);

            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
    }

    protected QRGenerateTransactionFlow qrGenerateTransactionFlow() {
        return new QRGenerateTransactionFlow.Stub() {
            @Override
            public void onProcess() throws RemoteException {
                invokeOnProcess();
            }

            @Override
            public void onError(int errorCode, String errorMessage) throws RemoteException {
                showError(errorMessage);
            }

            @Override
            public void onQrGenerateDone(QrGenerateData qrGenerateData) throws RemoteException {
                if (qrGenerateData != null) {
                    Log.d("DEBUG", "merchantTransId: " + qrGenerateData.getMerchantTransId());
                    Log.d("DEBUG", "reffNo: " + qrGenerateData.getReffNo());
                    Log.d("DEBUG", "amount: " + qrGenerateData.getAmount());
                    Log.d("DEBUG", "additionalAmount: " + qrGenerateData.getAdditionalAmount());
                    Log.d("DEBUG", "memberBankMid: " + qrGenerateData.getMemberBankMid());
                    Log.d("DEBUG", "memberBankTid: " + qrGenerateData.getMemberBankTid());
                    Log.d("DEBUG", "dateTransaction: " + qrGenerateData.getDateTransaction());
                    Log.d("DEBUG", "timeTransaction: " + qrGenerateData.getTimeTransaction());
                    Log.d("DEBUG", "paymentStatus: " + qrGenerateData.getPaymentStatus());
                    Log.d("DEBUG", "nmid: " + qrGenerateData.getNmid());
                    Log.d("DEBUG", "bankCode: " + qrGenerateData.getBankCode());
                    Log.d("DEBUG", "qrStringData: " + qrGenerateData.getQrStringData());
                } else {
                    Log.d("DEBUG", "qrGenerateData is null");
                }
                onDoneGenerateQREvent(qrGenerateData);
            }
        };
    }

    protected QRInquiryTimerFlow qrInquiryTimerFlow() {
        return new QRInquiryTimerFlow.Stub() {


            @Override
            public void onProcess() throws RemoteException {
                invokeOnProcess();
            }

            @Override
            public void onTimer(int i) throws RemoteException {
                Log.d("DEBUG", "TIMER INQUIRY QR: " + i);
            }

            @Override
            public void onError(int errorCode, String errorMessage) throws RemoteException {
                showError(errorMessage);
            }

            @Override
            public void onQrInquiryDone(QrInquiryData qrInquiryData) throws RemoteException {
                if (qrInquiryData != null) {
                    Log.d("DEBUG", "nameAcq: " + qrInquiryData.getNameAcq());
                    Log.d("DEBUG", "mercPan: " + qrInquiryData.getMercPan());
                    Log.d("DEBUG", "custName: " + qrInquiryData.getCustName());
                    Log.d("DEBUG", "custPan: " + qrInquiryData.getCustPan());
                    Log.d("DEBUG", "reffId: " + qrInquiryData.getReffId());
                    Log.d("DEBUG", "acqBankCode: " + qrInquiryData.getAcqBankCode());
                    Log.d("DEBUG", "issuerName: " + qrInquiryData.getIssuerName());
                    Log.d("DEBUG", "mid: " + qrInquiryData.getMid());
                    Log.d("DEBUG", "tid: " + qrInquiryData.getTid());
                    Log.d("DEBUG", "paymentType: " + qrInquiryData.getPaymentType());
                    Log.d("DEBUG", "feeAmount: " + qrInquiryData.getFeeAmount());
                    Log.d("DEBUG", "tipAmount: " + qrInquiryData.getTipAmount());
                    Log.d("DEBUG", "totalAmount: " + qrInquiryData.getTotalAmount());
                    Log.d("DEBUG", "transactionDate: " + qrInquiryData.getTransactionDate());
                    Log.d("DEBUG", "transactionTime: " + qrInquiryData.getTransactionTime());
                    Log.d("DEBUG", "refferenceNumber: " + qrInquiryData.getRefferenceNumber());
                    Log.d("DEBUG", "approvalCode: " + qrInquiryData.getApprovalCode());
                    Log.d("DEBUG", "appsUserId: " + qrInquiryData.getAppsUserId());
                } else {
                    Log.d("DEBUG", "qrInquiryData is null");
                }
                onDoneInquiryQREvent(qrInquiryData);
            }
        };
    }

    protected void onDoneGenerateQREvent(QrGenerateData qrGenerateData) {
        OnDoneGenerateQR event = getOnDoneGenerateQR();
        if(event != null) {
            runOnUiThread(() -> event.run(qrGenerateData));
        }
    }

    protected void onDoneInquiryQREvent(QrInquiryData qrInquiryData) {
        OnDoneInquiryQR event = getOnDoneInquiryQR();
        if(event != null) {
            runOnUiThread(() -> event.run(qrInquiryData));
        }
    }

    private void invokeOnProcess() {
        if (getOnProcess() != null) {
            runOnUiThread(()-> getOnProcess().run());
        }
    }


}
