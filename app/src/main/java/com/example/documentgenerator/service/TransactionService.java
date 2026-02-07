package com.example.documentgenerator.service;

import static com.example.documentgenerator.utils.Constant.OBJ_TRANSACTION_DAO;
import static com.example.documentgenerator.utils.Constant.OBJ_USER_DAO;

import com.example.documentgenerator.model.Transaction;
import com.example.documentgenerator.model.User;
import com.example.documentgenerator.model.db.TransactionDAO;
import com.example.documentgenerator.model.db.UserDAO;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class TransactionService extends BaseService{

    public static final String PROCESS_SHOW_TRANSACTION = "showTransaction";
    public static final String PROCESS_SAVE_TRANSACTION = "saveTransaction";
    public static final String PROCESS_COUNT_TRANSACTION = "countTransaction";
    public static final String PROCESS_CLEAR_TRANSACTION = "clearTransaction";
    public static final String PROCESS_GET_VOID_TRANSACTION = "getVoidTransaction";

    private OnShowAllTransaction onShowAllTransaction;
    private boolean isShowAll;
    private String currentProcess;
    private Transaction transaction;
    private OnShowVoidTransaction onShowVoidTransaction;
    private String traceNumber;


    protected OnShowAllTransaction getOnShowAllTransaction() {
        return onShowAllTransaction;
    }

    public TransactionService setOnShowAllTransaction(OnShowAllTransaction onShowAllTransaction) {
        this.onShowAllTransaction = onShowAllTransaction;
        return this;
    }

    public boolean isShowAll() {
        return isShowAll;
    }

    public TransactionService setShowAll(boolean showAll) {
        isShowAll = showAll;
        return this;
    }

    public String getCurrentProcess() {
        return currentProcess;
    }

    public TransactionService setCurrentProcess(String currentProcess) {
        this.currentProcess = currentProcess;
        return this;
    }

    public Transaction getTransaction() {
        return transaction;
    }

    public TransactionService setTransaction(Transaction transaction) {
        this.transaction = transaction;
        return this;
    }

    public OnShowVoidTransaction getOnShowVoidTransaction() {
        return onShowVoidTransaction;
    }

    public TransactionService setOnShowVoidTransaction(OnShowVoidTransaction onShowVoidTransaction) {
        this.onShowVoidTransaction = onShowVoidTransaction;
        return this;
    }

    public String getTraceNumber() {
        return traceNumber;
    }

    public TransactionService setTraceNumber(String traceNumber) {
        this.traceNumber = traceNumber;
        return this;
    }

    @Override
    public void start() {
        String currentProcess = getCurrentProcess();
        if(PROCESS_SHOW_TRANSACTION.equals(currentProcess)) {
            showAllTransaction();
        } else if(PROCESS_SAVE_TRANSACTION.equals(currentProcess)) {
            save(getTransaction());
        } else if(PROCESS_CLEAR_TRANSACTION.equals(currentProcess)) {
            clear();
        } else if(PROCESS_GET_VOID_TRANSACTION.equals(currentProcess)) {
            onShowVoid();
        }
    }

    public interface OnShowAllTransaction {
        void load(List<Transaction> lst);
    }

    public interface OnShowVoidTransaction {
        void load(Transaction transaction);
    }

    private void showAllTransaction() {
        if(isShowAll()) {
            List<Transaction> lst = getAllTransaction();
            if(lst != null) {
                onShowAllTransaction(lst);
            }

        } else {
            List<Transaction> lst = getAllTransaction();
            List<Transaction> temp = new ArrayList<>();

            if(lst != null) {
                int length = lst.size();

                for(int index = 0; index < (Math.min(length, 3)); index++) {
                    temp.add(Objects.requireNonNull(lst).get(index));
                }

                onShowAllTransaction(temp);
            }
        }
    }

    private List<Transaction> getAllTransaction() {
        try {
            TransactionDAO dao = (TransactionDAO) getObject(OBJ_TRANSACTION_DAO);
            return dao.getFinishedTransaction();
        } catch (Exception e) {
            e.printStackTrace();
            showErrorDialog(e);
        }
        return null;
    }

    protected void onShowAllTransaction(List<Transaction> lst) {
        OnShowAllTransaction event = getOnShowAllTransaction();
        if(event != null) {
            event.load(lst);
        }
    }

    protected void save(Transaction transaction) {
        try {
            if(transaction == null) return;
            TransactionDAO dao = (TransactionDAO) getObject(OBJ_TRANSACTION_DAO);
            dao.save(transaction);
        } catch (Exception e) {
            showErrorDialog(e);
        }
    }

    protected void clear() {
        try {
            TransactionDAO dao = (TransactionDAO) getObject(OBJ_TRANSACTION_DAO);
            dao.truncate();
        } catch (Exception e) {
            showErrorDialog(e);
        }
    }

    protected void onShowVoid() {
        try {
            TransactionDAO dao = (TransactionDAO) getObject(OBJ_TRANSACTION_DAO);
            Transaction transaction = dao.getVoidTransaction(getTraceNumber());
            OnShowVoidTransaction event = getOnShowVoidTransaction();
            if(event != null) {
                runOnUiThread(() -> event.load(transaction));
                onVoidDone(transaction);
            }
        } catch (Exception e) {
            showErrorDialog(e);
        }
    }

    protected void onVoidDone(Transaction transaction) {
        try {
            TransactionDAO dao = (TransactionDAO) getObject(OBJ_TRANSACTION_DAO);
            transaction.setTransactionStatus(Transaction.STATUS_VOIDED);
            dao.update(transaction);
        } catch (Exception e) {
            showErrorDialog(e);
        }
    }
}
