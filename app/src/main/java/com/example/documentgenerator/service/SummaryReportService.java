package com.example.documentgenerator.service;

import android.os.RemoteException;
import android.util.Log;

import java.util.List;

import id.co.yokkepaymentservice.aidl.IYokkePaymentAidlInterface;
import id.co.yokkepaymentservice.aidl.ReportTransactionFlow;
import id.co.yokkepaymentservice.aidl.model.DetailTransactionData;
import id.co.yokkepaymentservice.aidl.model.SummaryData;

public class SummaryReportService extends BaseService{
    private Runnable onProgress;
    private OnDone onDone;
    private boolean isAutoPrint;

    private OnErrorMessage errorMessage;

    private int reportType;


    public interface OnErrorMessage{
        void run (String message);
    }
    public interface OnDone{
        void run (List<SummaryData> data);
    }

    @Override
    public void start() {
        startInBackground();
    }

    private void startInBackground() {
        IYokkePaymentAidlInterface aidlInterface = getAidlInterface();
        if (aidlInterface != null) {
            try {
                aidlInterface.startReport(reportFlow(),getReportType() ,isAutoPrint());

            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
    }

    private ReportTransactionFlow reportFlow() {
        return new ReportTransactionFlow.Stub() {
            @Override
            public void onProcess() {
                invokeOnProgress();
            }

            @Override
            public void onError(int errorCode, String errorMessage)  {
                invokeOnError(errorMessage);
            }

            @Override
            public void onDone(List<SummaryData> list)  {
                if(list.size() > 0) {
                    SummaryData data = list.get(0);
                    List<DetailTransactionData> detailList = data.getDetailTransactionDataList();
                    for(DetailTransactionData detailData : detailList) {
                        Log.d("DEBUG AUDIT", "\t\t======= DETAIL TRANSACTION =======");
                        Log.d("DEBUG AUDIT", "\t\tTransaction Type : " + detailData.getType());
                        Log.d("DEBUG AUDIT", "\t\tReff Id : " + detailData.getReffId());
                        Log.d("DEBUG AUDIT", "\t\tReff no : " + detailData.getReffNo());
                        Log.d("DEBUG AUDIT", "\t\tCard number : " + detailData.getCardNo());
                        Log.d("DEBUG AUDIT", "\t\tCard Type : " + detailData.getCardType());
                        Log.d("DEBUG AUDIT", "\t\tExpired Card : " + detailData.getExpCard());
                        Log.d("DEBUG AUDIT", "\t\tTrace No : " + detailData.getTraceNo());
                        Log.d("DEBUG AUDIT", "\t\tApproval Code : " + detailData.getApprovalCode());
                        Log.d("DEBUG AUDIT", "\t\tAmount: " + detailData.getAmount());
                        Log.d("DEBUG AUDIT", "\t\tAdditional Amount : " + detailData.getAdditionalAmount());
                        Log.d("DEBUG AUDIT", "\t\tRedeem Amount : " + detailData.getRedeemAmount());
                        Log.d("DEBUG AUDIT", "\t\tDate Transaction: " + detailData.getDateTransaction());
                        Log.d("DEBUG AUDIT", "\t\tTime Transaction : " + detailData.getTimeTransaction());
                        Log.d("DEBUG AUDIT", "\n\n");

                    }
                }
                invokeOnDone(list);
            }

        };
    }

    private void invokeOnProgress() {
        if (getOnProgress() != null) {
            runOnUiThread(()->getOnProgress().run());
        }
    }

    private void invokeOnDone(List<SummaryData> data) {
        if (getOnDone() != null) {
            runOnUiThread(()->getOnDone().run(data));
        }
    }

    private void invokeOnError(String message) {
        if (getErrorMessage() != null) {
            runOnUiThread(()->getErrorMessage().run(message));
        }
    }

    public Runnable getOnProgress() {
        return onProgress;
    }

    public SummaryReportService setOnProgress(Runnable onProgress) {
        this.onProgress = onProgress;
        return this;
    }

    public OnDone getOnDone() {
        return onDone;
    }

    public SummaryReportService setOnDone(OnDone onDone) {
        this.onDone = onDone;
        return this;
    }

    public OnErrorMessage getErrorMessage() {
        return errorMessage;
    }

    public SummaryReportService setErrorMessage(OnErrorMessage errorMessage) {
        this.errorMessage = errorMessage;
        return this;
    }

    public int getReportType() {
        return reportType;
    }

    public SummaryReportService setReportType(int reportType) {
        this.reportType = reportType;
        return this;
    }

    public boolean isAutoPrint() {
        return isAutoPrint;
    }

    public SummaryReportService setAutoPrint(boolean autoPrint) {
        isAutoPrint = autoPrint;
        return this;
    }
}
