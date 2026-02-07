package com.example.documentgenerator.model;

import com.example.documentgenerator.model.db.WithTimestamp;
import com.example.documentgenerator.utils.Constant;
import com.example.documentgenerator.utils.DateUtils;
import com.j256.ormlite.field.DatabaseField;

import java.util.Date;

public class Transaction implements WithTimestamp {

    public static final String FIELD_ID = Constant.ID;
    public static final String FIELD_CUSTOMER_NAME = "nama_pelanggan";
    public static final String FIELD_PLAT_NO = "plat_no";
    public static final String FIELD_KENDARAAN = "data_kendaraan";
    public static final String FIELD_QUANTITY = "quantity_liter";
    public static final String FIELD_BBM = "pilihan_bbm";
    public static final String FIELD_DISPENSER = "dispenser";
    public static final String FIELD_AMOUNT = "amount";
    public static final String FIELD_LOYALTY_REWARD = "loyalty_poin_reward";
    public static final String FIELD_LOYALTY_USE = "loyalty_poin_use";
    public static final String FIELD_TRANSACTION_STATUS = "transaction_status";
    public static final String FIELD_NOMOR_TRANSAKSI = "nomor_transaksi";
    public static final String FIELD_REDEEM_AMOUNT = "redeem_amount";
    public static final String FIELD_PAYMENT_METHOD = "payment_method";

    public static final String STATUS_ON_PROCESS = "onProcess";
    public static final String STATUS_FINISHED = "finished";
    public static final String STATUS_VOIDED = "voided";

    @DatabaseField(columnName = FIELD_ID, canBeNull = false, generatedId = true)
    private Integer id;

    @DatabaseField(columnName = FIELD_CUSTOMER_NAME)
    private String customerName;

    @DatabaseField(columnName = FIELD_PLAT_NO)
    private String platNo;

    @DatabaseField(columnName = FIELD_KENDARAAN)
    private String kendaraan;

    @DatabaseField(columnName = FIELD_QUANTITY)
    private double quantity;

    @DatabaseField(columnName = FIELD_BBM)
    private String bbm;

    @DatabaseField(columnName = FIELD_DISPENSER)
    private String pompa;

    @DatabaseField(columnName = FIELD_AMOUNT)
    private long amount;

    @DatabaseField(columnName = FIELD_LOYALTY_REWARD)
    private long loyaltyReward;

    @DatabaseField(columnName = FIELD_LOYALTY_USE)
    private long loyaltyUse;

    @DatabaseField(columnName = FIELD_PAYMENT_METHOD)
    private String paymentMethod;

    @DatabaseField(columnName = FIELD_TRANSACTION_STATUS)
    private String  transactionStatus;

    @DatabaseField(columnName = "amount_per_liter")
    private long amountPerLiter;

    @DatabaseField(columnName = Constant.CHANGED_TIMESTAMP, canBeNull = false)
    private long changedTimestamp;

    @DatabaseField(columnName = FIELD_NOMOR_TRANSAKSI)
    private String traceNumber;

    @DatabaseField(columnName = FIELD_REDEEM_AMOUNT)
    private long redeemAmount;

    private String bankCode;

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public long getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getPlatNo() {
        if(platNo == null) {
            return "";
        }
        return platNo;
    }

    public void setPlatNo(String platNo) {
        this.platNo = platNo;
    }

    public String getKendaraan() {
        return kendaraan;
    }

    public void setKendaraan(String kendaraan) {
        this.kendaraan = kendaraan;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public String getBbm() {
        return bbm;
    }

    public void setBbm(String bbm) {
        this.bbm = bbm;
    }

    public String getPompa() {
        return pompa;
    }

    public void setPompa(String pompa) {
        this.pompa = pompa;
    }

    public long getAmount() {
        return amount;
    }

    public void setAmount(long amount) {
        this.amount = amount;
    }

    public long getLoyaltyReward() {
        return loyaltyReward;
    }

    public void setLoyaltyReward(long loyaltyReward) {
        this.loyaltyReward = loyaltyReward;
    }

    public long getLoyaltyUse() {
        return loyaltyUse;
    }

    public void setLoyaltyUse(long loyaltyUse) {
        this.loyaltyUse = loyaltyUse;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getTransactionStatus() {
        return transactionStatus;
    }

    public void setTransactionStatus(String transactionStatus) {
        this.transactionStatus = transactionStatus;
    }

    public long getAmountPerLiter() {
        return amountPerLiter;
    }

    public void setAmountPerLiter(long amountPerLiter) {
        this.amountPerLiter = amountPerLiter;
    }

    public String getTraceNumber() {
        return traceNumber;
    }

    public void setTraceNumber(String traceNumber) {
        this.traceNumber = traceNumber;
    }

    public long getRedeemAmount() {
        return redeemAmount;
    }

    public void setRedeemAmount(long redeemAmount) {
        this.redeemAmount = redeemAmount;
    }

    @Override
    public Date getChangedTimestamp() {
        return DateUtils.unpackLong(changedTimestamp);
    }

    public void setChangedTimestamp(Date changedTimestamp) {
        this.changedTimestamp = DateUtils.packAsLong(changedTimestamp);
    }

    public String getBankCode() {
        return bankCode;
    }

    public void setBankCode(String bankCode) {
        this.bankCode = bankCode;
    }
}
