package com.example.documentgenerator.model;

public class TransactionSummary {

    private long saleCount;
    private long saleTotalAmount;
    private long voidCount;
    private long voidTotalAmount;

    public long getSaleCount() {
        return saleCount;
    }

    public void setSaleCount(long saleCount) {
        this.saleCount = saleCount;
    }

    public long getSaleTotalAmount() {
        return saleTotalAmount;
    }

    public void setSaleTotalAmount(long saleTotalAmount) {
        this.saleTotalAmount = saleTotalAmount;
    }

    public long getVoidCount() {
        return voidCount;
    }

    public void setVoidCount(long voidCount) {
        this.voidCount = voidCount;
    }

    public long getVoidTotalAmount() {
        return voidTotalAmount;
    }

    public void setVoidTotalAmount(long voidTotalAmount) {
        this.voidTotalAmount = voidTotalAmount;
    }
}
