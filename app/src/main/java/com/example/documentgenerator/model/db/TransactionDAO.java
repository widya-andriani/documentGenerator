package com.example.documentgenerator.model.db;

import static com.example.documentgenerator.model.Transaction.FIELD_AMOUNT;
import static com.example.documentgenerator.model.Transaction.FIELD_NOMOR_TRANSAKSI;
import static com.example.documentgenerator.model.Transaction.FIELD_PAYMENT_METHOD;
import static com.example.documentgenerator.model.Transaction.FIELD_TRANSACTION_STATUS;
import static com.example.documentgenerator.model.Transaction.STATUS_FINISHED;
import static com.example.documentgenerator.model.Transaction.STATUS_ON_PROCESS;
import static com.example.documentgenerator.model.Transaction.STATUS_VOIDED;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.documentgenerator.db.DAO;
import com.example.documentgenerator.db.Database;
import com.example.documentgenerator.exceptions.QueryException;
import com.example.documentgenerator.model.Transaction;
import com.example.documentgenerator.model.TransactionSummary;
import com.j256.ormlite.dao.GenericRawResults;
import com.j256.ormlite.dao.RuntimeExceptionDao;
import com.j256.ormlite.field.DataType;
import com.j256.ormlite.stmt.Where;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO extends DAO<Transaction, Integer> {

    public TransactionDAO(Database database) {
        super(database, Transaction.class);
    }

    @Nullable
    public Transaction lastTrans() throws Exception {
        try {
            return getDAO().queryBuilder()
                    .orderBy(Transaction.FIELD_ID, false)
                    .where().eq(FIELD_TRANSACTION_STATUS, STATUS_ON_PROCESS)
                    .queryForFirst();
        } catch (SQLException e) {
            throw new Exception("SQL Error " + ": last transaction", e);
        }
    }

    @Nullable
    public Transaction lastTransVoid() throws Exception {
        try {
            return getDAO().queryBuilder()
                    .orderBy(Transaction.FIELD_ID, false)
                    .where().eq(FIELD_TRANSACTION_STATUS, STATUS_VOIDED)
                    .queryForFirst();
        } catch (SQLException e) {
            throw new Exception("SQL Error " + ": last transaction", e);
        }
    }

    @Nullable
    public Transaction getVoidTransaction(String traceNumber) throws Exception {
        try {
            return getDAO().queryBuilder()
                    .orderBy(Transaction.FIELD_ID, false)
                    .where().eq(FIELD_NOMOR_TRANSAKSI, traceNumber)
                    .and().eq(FIELD_TRANSACTION_STATUS, STATUS_FINISHED)
                    .queryForFirst();
        } catch (SQLException e) {
            throw new Exception("SQL Error " + ": last transaction", e);
        }
    }

    public void updateStatus() throws Exception {
        Transaction transaction = lastTrans();
        if(transaction != null) {
            transaction.setTransactionStatus(STATUS_FINISHED);
            update(transaction);
        }
    }

    protected Where<Transaction, Integer> whereTransactionType(String status) throws SQLException {
        return getDAO().queryBuilder().orderBy(Transaction.FIELD_ID, false).where().eq(FIELD_TRANSACTION_STATUS, status);
    }

    public List<Transaction> getFinishedTransaction() throws QueryException {
        try {
            List<Transaction> result = whereTransactionType(STATUS_FINISHED).query();
            return !result.isEmpty() ? result : null;
        } catch (SQLException e) {
            throw new QueryException("Query Error" + " by status", e);
        }
    }

//    public @NonNull
//    List<TransactionSummary> countAmountTransactionSuccess() throws Exception {
//        RuntimeExceptionDao<Transaction, Integer> dao = getDAO();
//        List<TransactionSummary> result = new ArrayList<>();
//
//        String sql = dao.queryBuilder()
//                .selectRaw(
//                        FIELD_PAYMENT_METHOD,
//                        sum(FIELD_AMOUNT)
//                )
//                .groupBy(FIELD_PAYMENT_METHOD)
//                .where().eq(FIELD_TRANSACTION_STATUS, STATUS_FINISHED)
//                .prepareStatementString();
//
//        try (GenericRawResults<Object[]> records = dao.queryRaw(sql, new DataType[]{
//                DataType.INTEGER, DataType.STRING, DataType.STRING, DataType.LONG,
//                DataType.LONG, DataType.LONG, DataType.LONG, DataType.LONG, DataType.LONG,
//        })) {
//            for (Object[] fields : records) {
//
//            }
//        }
//        return result;
//    }

}
