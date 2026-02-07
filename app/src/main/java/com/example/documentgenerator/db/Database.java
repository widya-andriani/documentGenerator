package com.example.documentgenerator.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import com.example.documentgenerator.exceptions.DatabaseStructureError;
import com.j256.ormlite.android.apptools.OrmLiteSqliteOpenHelper;
import com.j256.ormlite.db.DatabaseType;
import com.j256.ormlite.support.ConnectionSource;
import com.j256.ormlite.table.DatabaseTableConfig;
import com.j256.ormlite.table.TableUtils;

import java.sql.SQLException;
import java.util.LinkedList;
import java.util.List;

public class Database extends OrmLiteSqliteOpenHelper {

    protected static final String TAG = "Database";
    private static final int DATABASE_VERSION = 3;
    private final List<Class<?>> models = new LinkedList<>();
    private static final String STRUCTURE_ERROR_MSG = "Error creating database structure\nProgram unstable\nForce To Quit";

    public Database(Context context, String dbFilename) {
        super(context, dbFilename, null, DATABASE_VERSION);
    }

    public List<Class<?>> getModels() {
        return models;
    }

    public void addModel(Class<?> clazz) {
        getModels().add(clazz);
    }

    @Override
    public void onCreate(SQLiteDatabase sqlite, ConnectionSource connectionSource) {
        try {
            createTables();
        } catch (Exception e) {
            e.printStackTrace();
            throw new DatabaseStructureError(STRUCTURE_ERROR_MSG);
        }
    }

    protected void createTables() throws SQLException {
        ConnectionSource connectionSource = getConnectionSource();
        for (Class<?> clazz : getModels()) {
            createTable(connectionSource, clazz);
        }
    }

    protected void createTable(ConnectionSource cs, Class<?> clazz) throws SQLException {
        TableUtils.createTableIfNotExists(cs, clazz);
    }

    @Override
    public void onUpgrade(SQLiteDatabase database, ConnectionSource connectionSource, int oldVersion, int newVersion) {
        try {
            DatabaseType databaseType = connectionSource.getDatabaseType();
            for (Class<?> clazz : getModels()) {
                String name = DatabaseTableConfig.extractTableName(databaseType,clazz);
                if(!"cache".equals(name) && !"print_images".equals(name)) {
                    database.execSQL("DROP TABLE IF EXISTS " + name);
                    createTable(connectionSource, clazz);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new DatabaseStructureError(STRUCTURE_ERROR_MSG);
        }
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.execSQL("PRAGMA synchronous=FULL");
    }
}
