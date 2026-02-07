package com.example.documentgenerator.service;


import static com.example.documentgenerator.utils.Constant.OBJ_TRANSACTION_DAO;

import android.os.RemoteException;
import android.util.Log;

import com.example.documentgenerator.model.Transaction;
import com.example.documentgenerator.model.db.TransactionDAO;

import id.co.yokkepaymentservice.aidl.LoyaltyTransactionFlow;
import id.co.yokkepaymentservice.aidl.Option;
import id.co.yokkepaymentservice.aidl.SaleTransactionFlow;
import id.co.yokkepaymentservice.aidl.ConfirmationStatus;
import id.co.yokkepaymentservice.aidl.IYokkePaymentAidlInterface;
import id.co.yokkepaymentservice.aidl.UserPoint;
import id.co.yokkepaymentservice.aidl.model.LoyaltyData;
import id.co.yokkepaymentservice.aidl.model.QrInquiryData;
import id.co.yokkepaymentservice.aidl.model.TransactionData;

public class CardSaleService extends BaseService {

    private OnSaleDone onSaleDone;
    private long amount;
    private OnChoosePoint onChoosePoint;
    private OnInputRedeem onInputRedeem;
    private OnConfirmationRedemption onConfirmationRedemption;
    private String transactionType;
    private OnCheckSignature onCheckSignature;
    private OnChooseApplets onChooseApplets;
    private OnAdditionalReadCard onAdditionalReadCard;
    private Runnable onReversalProcess;
    private Runnable onReversalDone;
    private OnQrTapDone onQrTapDone;

    public static final String TRANSACTION_TYPE_SALE ="Sale";
    public static final String TRANSACTION_TYPE_REDEMPTION ="Redemption";
    public static final String TRANSACTION_TYPE_QRIS_TAP ="QrisTap";

    @Override
    public void start() {
        callService();
    }

    protected void callService() {
        IYokkePaymentAidlInterface aidlInterface = getAidlInterface();
        if (aidlInterface != null) {
            try {
                if(TRANSACTION_TYPE_SALE.equals(getTransactionType())) {
                    aidlInterface.startSale(getAmount(), cardSaleCallback(), loyaltyTransactionFlow() , true );
                } else if(TRANSACTION_TYPE_REDEMPTION.equals(getTransactionType())) {
                    aidlInterface.startRedemption(getAmount(), cardSaleCallback(), true);
                } else if(TRANSACTION_TYPE_QRIS_TAP.equals(getTransactionType())) {
                    aidlInterface.startQrisTap(getAmount(), cardSaleCallback(), true);
                }

            } catch (RemoteException e) {
                e.printStackTrace();
            }
        } else {
            showError("aidl interface null");
        }
    }

    protected SaleTransactionFlow cardSaleCallback() {
        return new SaleTransactionFlow.Stub() {
            @Override
            public void onProcess() throws RemoteException {
                onLoading(true);
            }

            @Override
            public void onCardConfirmation(String cardNumber, String cardholderName, String expiredCard, ConfirmationStatus status) throws RemoteException {
                Log.d("DEBUG", ">>> card Number : " + cardNumber + " cardHolderName : " + cardholderName + " expired : " + expiredCard);
                status.accept();
            }

            @Override
            public void onCheckSignature(ConfirmationStatus confirmationStatus) {
                OnCheckSignature callback = getOnCheckSignature();
                if(callback != null) {
                    runOnUiThread(() -> callback.check(confirmationStatus));
                }
            }

            @Override
            public void onChooseEmvApplication(String[] strings, Option option) throws RemoteException {
                selectApplets(strings, option);
            }

            @Override
            public void onAdditionalReadCardAction(String s, String s1, ConfirmationStatus confirmationStatus) throws RemoteException {
                additionalActionreadCard(s, s1, confirmationStatus);
            }

            @Override
            public void onError(int error, String errorMessage) throws RemoteException {
                showError(errorMessage);
            }

            @Override
            public void onSaleDone(TransactionData transactionData) {
                Log.d("DEBUG", "\n=========== DEBUG HASIL TRANSAKSI ==============");
                Log.d("DEBUG", "amount : " + transactionData.getTransactionAmount());
                Log.d("DEBUG", "transaction type : " + transactionData.getTransactionType());
                Log.d("DEBUG", "card number : " + transactionData.getCardNumber());
                Log.d("DEBUG", "cardholder name : " + transactionData.getCardHolderName());
                Log.d("DEBUG", "cardInfo : " + transactionData.getCardBrand() + " " + transactionData.getCardType());
                Log.d("DEBUG", "============= E N D ================\n\n");

                if(transactionData.getLoyaltyData() != null) {
                    LoyaltyData loyaltyData = transactionData.getLoyaltyData();

                    Log.d("DEBUG", "\n=========== DEBUG HASIL LOYALTY ==============");
                    Log.d("DEBUG", "loyaltyRedeemedType : " + loyaltyData.getLoyaltyRedeemedType());
                    Log.d("DEBUG", "loyaltyRedeemedName : " + loyaltyData.getLoyaltyRedeemedName());
                    Log.d("DEBUG", "pointRedeemed : " + loyaltyData.getPointRedeemed());
                    Log.d("DEBUG", "redeemAmount : " + loyaltyData.getRedeemAmount());
                    Log.d("DEBUG", "cardBalance : " + loyaltyData.getCardBalance());
                    Log.d("DEBUG", "============= E N D ================\n\n");
                }

                updateTraceNumber(transactionData);
                onSaleServiceDone(transactionData);
            }

            @Override
            public void onQrTapDone(QrInquiryData qrInquiryData) throws RemoteException {
                onLoading(false);
                Log.d("DEBUG", "======== QR TAP DONE ========");
                Log.d("DEBUG", "\t\tnameAcq :" + qrInquiryData.getNameAcq());
                Log.d("DEBUG", "\t\tmerchant pan :" + qrInquiryData.getMercPan());
                Log.d("DEBUG", "\t\tcustomer name :" + qrInquiryData.getCustName() + "\t\tcustomer pan :" + qrInquiryData.getCustPan());
                Log.d("DEBUG", "\t\treff id :" + qrInquiryData.getReffId());
                Log.d("DEBUG", "\t\tacquirer bank :" + qrInquiryData.getAcqBankCode() + "\t\tissuer name :" + qrInquiryData.getIssuerName());
                Log.d("DEBUG", "\t\tmid :" + qrInquiryData.getMid() + "\t\ttid :" + qrInquiryData.getTid());
                Log.d("DEBUG", "\t\tpayment type :" + qrInquiryData.getPaymentType());
                Log.d("DEBUG", "\t\tfee amount :" + qrInquiryData.getFeeAmount() + "\t\ttip amount :" + qrInquiryData.getTipAmount());
                Log.d("DEBUG", "\t\ttotal amount :" + qrInquiryData.getTotalAmount());
                Log.d("DEBUG", "\t\ttransaction date :" + qrInquiryData.getTransactionDate()  + "\t\ttime :" + qrInquiryData.getTransactionTime());
                Log.d("DEBUG", "\t\trefference number :" + qrInquiryData.getRefferenceNumber());
                Log.d("DEBUG", "\t\tapproval code :" + qrInquiryData.getApprovalCode());
                Log.d("DEBUG", "\t\tapp issuer id :" + qrInquiryData.getAppsUserId());
                onQrTapProcessDone(qrInquiryData);
            }

            @Override
            public void onReversalProcess() {
                onReversalProcessUI();
            }

            @Override
            public void onReversalDone() {
                onReversalDoneUI();
            }

        };
    }

    private void onSaleServiceDone(TransactionData transactionData) {
        OnSaleDone onSaleDone = getOnSaleDone();
        if(onSaleDone != null) {
            runOnUiThread(() -> onSaleDone.run(transactionData));
        }
    }

    private void onQrTapProcessDone(QrInquiryData qrInquiryData) {
        OnQrTapDone callback = getOnQrTapDone();
        if(callback != null) {
            runOnUiThread(() -> callback.run(qrInquiryData));
        }
    }

    protected void updateTraceNumber(TransactionData data) {
        try {
            TransactionDAO dao = (TransactionDAO) getObject(OBJ_TRANSACTION_DAO);
            Transaction transaction = dao.lastTrans();
            if(transaction != null) {
                String traceNumber = data.getTraceNumber();
                transaction.setTraceNumber(traceNumber);

                LoyaltyData loyaltyData = data.getLoyaltyData();
                if(loyaltyData != null) {
                    long redeemAmount = loyaltyData.getRedeemAmount();
                    if(redeemAmount > 0) {
                        transaction.setRedeemAmount(redeemAmount);
                    }
                }
                dao.update(transaction);
            }
        } catch (Exception e) {
            showErrorDialog(e);
        }
    }

    protected void selectApplets(String[] items, Option option) {
        OnChooseApplets callback = getOnChooseApplets();
        if(callback != null) {
            runOnUiThread(() -> callback.run(items, option));
        }
    }

    protected void additionalActionreadCard(String title, String message, ConfirmationStatus confirmationStatus) {
        OnAdditionalReadCard callback = getOnAdditionalReadCard();
        if(callback != null) {
            runOnUiThread(() -> callback.run(title, message, confirmationStatus));
        }
    }

    protected void onReversalProcessUI() {
        Runnable event = getOnReversalProcess();
        if(event != null) {
            runOnUiThread(event::run);
        }
    }

    protected void onReversalDoneUI() {
        Runnable event = getOnReversalDone();
        if(event != null) {
            runOnUiThread(event::run);
        }
    }

    protected LoyaltyTransactionFlow loyaltyTransactionFlow() {
        return new LoyaltyTransactionFlow.Stub() {
            @Override
            public void onChoosePoint(String[] strings, String s, Option loyaltyOption) {
                OnChoosePoint callback = getOnChoosePoint();
                if(callback != null) {
                    runOnUiThread(() -> callback.run(strings, s, loyaltyOption));
                }
            }

            @Override
            public void confirmRedeemLoyalty(long l, long l1, String s, ConfirmationStatus confirmationStatus)  {
                OnConfirmationRedemption callback = getOnConfirmationRedemption();
                if(callback != null) {
                    runOnUiThread(() -> callback.run(l, l1, "", confirmationStatus));
                }
            }

            @Override
            public void inputPoolRedeem(long l, long l1, UserPoint userPoint)  {
                OnInputRedeem callback = getOnInputRedeem();
                if(callback != null) {
                    runOnUiThread(() ->callback.run(l, l1, userPoint));
                }
            }
        };
    }

    public interface OnSaleDone {
        void run(TransactionData transactionData);
    }

    public interface OnChoosePoint {
        void run(String[] points, String state, Option loyaltyOption);
    }

    public interface OnInputRedeem {
        void run(long l, long l1, UserPoint userPoint);
    }

    public interface OnConfirmationRedemption {
        void run(long l, long l1, String s, ConfirmationStatus confirmationStatus);
    }

    public interface OnQrTapDone {
        void run(QrInquiryData qrInquiryData);
    }

    public interface OnCheckSignature {
        void check(ConfirmationStatus confirmationStatus);
    }

    public interface OnChooseApplets {
        void run(String[] items, Option option);
    }

    public interface OnAdditionalReadCard {
        void run(String title, String message, ConfirmationStatus confirmationStatus);
    }

    public OnSaleDone getOnSaleDone() {
        return onSaleDone;
    }

    public CardSaleService setOnSaleDone(OnSaleDone onSaleDone) {
        this.onSaleDone = onSaleDone;
        return this;
    }

    public OnChoosePoint getOnChoosePoint() {
        return onChoosePoint;
    }

    public CardSaleService setOnChoosePoint(OnChoosePoint onChoosePoint) {
        this.onChoosePoint = onChoosePoint;
        return this;
    }

    public OnInputRedeem getOnInputRedeem() {
        return onInputRedeem;
    }

    public CardSaleService setOnInputRedeem(OnInputRedeem onInputRedeem) {
        this.onInputRedeem = onInputRedeem;
        return this;
    }

    public OnConfirmationRedemption getOnConfirmationRedemption() {
        return onConfirmationRedemption;
    }

    public CardSaleService setOnConfirmationRedemption(OnConfirmationRedemption onConfirmationRedemption) {
        this.onConfirmationRedemption = onConfirmationRedemption;
        return this;
    }

    public long getAmount() {
        return amount;
    }

    public CardSaleService setAmount(long amount) {
        this.amount = amount;
        return this;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public CardSaleService setTransactionType(String transactionType) {
        this.transactionType = transactionType;
        return this;
    }

    public OnCheckSignature getOnCheckSignature() {
        return onCheckSignature;
    }

    public CardSaleService setOnCheckSignature(OnCheckSignature onCheckSignature) {
        this.onCheckSignature = onCheckSignature;
        return this;
    }

    public OnChooseApplets getOnChooseApplets() {
        return onChooseApplets;
    }

    public CardSaleService setOnChooseApplets(OnChooseApplets onChooseApplets) {
        this.onChooseApplets = onChooseApplets;
        return this;
    }

    public OnAdditionalReadCard getOnAdditionalReadCard() {
        return onAdditionalReadCard;
    }

    public CardSaleService setOnAdditionalReadCard(OnAdditionalReadCard onAdditionalReadCard) {
        this.onAdditionalReadCard = onAdditionalReadCard;
        return this;
    }

    public Runnable getOnReversalProcess() {
        return onReversalProcess;
    }

    public CardSaleService setOnReversalProcess(Runnable onReversalProcess) {
        this.onReversalProcess = onReversalProcess;
        return this;
    }

    public Runnable getOnReversalDone() {
        return onReversalDone;
    }

    public CardSaleService setOnReversalDone(Runnable onReversalDone) {
        this.onReversalDone = onReversalDone;
        return this;
    }

    public OnQrTapDone getOnQrTapDone() {
        return onQrTapDone;
    }

    public CardSaleService setOnQrTapDone(OnQrTapDone onQrTapDone) {
        this.onQrTapDone = onQrTapDone;
        return this;
    }
}
