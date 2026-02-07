package com.example.documentgenerator.utils;

import static com.example.documentgenerator.utils.Constant.OBJ_CARD_SALE_SERVICE;
import static com.example.documentgenerator.utils.Constant.OBJ_DATABASE;
import static com.example.documentgenerator.utils.Constant.OBJ_EMONEY_LOGON_SERVICE;
import static com.example.documentgenerator.utils.Constant.OBJ_OTA_SERVICE;
import static com.example.documentgenerator.utils.Constant.OBJ_QR_PAYMENT_SERVICE;
import static com.example.documentgenerator.utils.Constant.OBJ_SUMMARY_SERVICE;
import static com.example.documentgenerator.utils.Constant.OBJ_TRANSACTION_DAO;
import static com.example.documentgenerator.utils.Constant.OBJ_TRANSACTION_MODEL;
import static com.example.documentgenerator.utils.Constant.OBJ_TRANSACTION_SERVICE;
import static com.example.documentgenerator.utils.Constant.OBJ_USER_DAO;
import static com.example.documentgenerator.utils.Constant.OBJ_USER_MODEL;
import static com.example.documentgenerator.utils.Constant.OBJ_USER_SERVICE;

import android.content.Context;

import com.example.documentgenerator.db.Database;
import com.example.documentgenerator.model.Transaction;
import com.example.documentgenerator.model.User;
import com.example.documentgenerator.model.db.TransactionDAO;
import com.example.documentgenerator.model.db.UserDAO;
import com.example.documentgenerator.service.CardSaleService;
import com.example.documentgenerator.service.EmoneyService;
import com.example.documentgenerator.service.OTAService;
import com.example.documentgenerator.service.QRGenerateService;
import com.example.documentgenerator.service.SummaryReportService;
import com.example.documentgenerator.service.TransactionService;
import com.example.documentgenerator.service.UserService;

public class AppFactory extends PertaminaFactory {

    private Context context;

    public AppFactory(Context context) {
        this.context = context;
    }

    @Override
    public PertaminaFactory start() throws Exception {
        initDatabases(context);
        initServices();
        return this;
    }

    private void initDatabases(Context context) {

        // setup database
        String databasePath = context.getDatabasePath("pertamina.db").getAbsolutePath();
        Database database = new Database(context, databasePath);
        database.setWriteAheadLoggingEnabled(true);

        set(OBJ_DATABASE, () -> database);

        TransactionDAO transactionDAO = new TransactionDAO(database);
        UserDAO userDAO = new UserDAO(database);

        set(OBJ_TRANSACTION_DAO, () -> transactionDAO);
        set(OBJ_USER_DAO, () -> userDAO);

        set(OBJ_TRANSACTION_MODEL, Transaction::new);
        set(OBJ_USER_MODEL, User::new);


    }

    private void initServices() {
        set(OBJ_TRANSACTION_SERVICE, TransactionService::new);
        set(OBJ_USER_SERVICE, UserService::new);
        set(OBJ_CARD_SALE_SERVICE, CardSaleService::new);
        set(OBJ_QR_PAYMENT_SERVICE, QRGenerateService::new);
        set(OBJ_EMONEY_LOGON_SERVICE, EmoneyService::new);
        set(OBJ_SUMMARY_SERVICE, SummaryReportService::new);
        set(OBJ_OTA_SERVICE, OTAService::new);
    }

}
