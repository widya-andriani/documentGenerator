package com.example.documentgenerator.db;

import androidx.annotation.Nullable;

import com.example.documentgenerator.exceptions.QueryException;
import com.example.documentgenerator.model.db.WithTimestamp;
import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.RuntimeExceptionDao;
import com.j256.ormlite.table.TableUtils;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

public class DAO<M, P> implements Truncateable{
    private String tag;
    private RuntimeExceptionDao<M, P> internalDAO;
    private Class<?> modelClass;
    protected static final String COUNT_ALL = "count(*)";

    public DAO(Database database, Class<M> modelClass) {
        setModelClass(modelClass);
        setDao(database.getRuntimeExceptionDao(modelClass));
        database.addModel(modelClass);
        setTag("dao->" + modelClass.getName());
    }

    protected RuntimeExceptionDao<M, P> getDAO() {
        return internalDAO;
    }

    protected void setDao(RuntimeExceptionDao<M, P> dao) {
        this.internalDAO = dao;
    }

    protected String getTag() {
        return tag;
    }

    protected void setTag(String tag) {
        this.tag = tag;
    }

    protected Class<?> getModelClass() {
        return modelClass;
    }

    protected void setModelClass(Class<?> modelClass) {
        this.modelClass = modelClass;
    }

    protected static String sum(String field) {
        return "sum(\"" + field + "\")";
    }

    protected static String min(String field) {
        return "min(\"" + field + "\")";
    }

    protected static String max(String field) {
        return "max(\"" + field + "\")";
    }

    /**
     * insert model
     *
     * @return true if success, false if error
     */
    public boolean insert(M model) throws QueryException {
        try {
            if (model instanceof WithTimestamp) {
                WithTimestamp ts = (WithTimestamp) model;
                ts.setChangedTimestamp(new Date());
            }
            getDAO().create(model);
            return true;
        } catch (RuntimeException e) {
            e.printStackTrace();
            throw new QueryException("ERROR INSERT model " + getModelClass().getName(), e);
        }
    }

    public void insert(List<M> models) {
        getDAO().callBatchTasks(() -> {
            for (M model : models) {
                insert(model);
            }
            return true;
        });
    }

    /**
     * update model with same primary key
     */
    public boolean update(M model) throws QueryException {
        try {
            if (model instanceof WithTimestamp) {
                WithTimestamp ts = (WithTimestamp) model;
                ts.setChangedTimestamp(new Date());
            }
            getDAO().update(model);
            return true;
        } catch (RuntimeException e) {
            throw new QueryException("ERROR UPDATE model " + getModelClass().getName(), e);
        }
    }

    /**
     * create if not exist, update if exist
     */
    public boolean save(M model) throws Exception {
        try {
            if (model instanceof WithTimestamp) {
                WithTimestamp ts = (WithTimestamp) model;
                ts.setChangedTimestamp(new Date());
            }
            Dao.CreateOrUpdateStatus status = getDAO().createOrUpdate(model);
            return status.isCreated() || status.isUpdated();
        } catch (RuntimeException e) {
            e.printStackTrace();
            throw new QueryException("Error saving model " + getModelClass().getName(), e);
        }
    }

    /**
     * save all models
     */
    public void save(List<M> models) {
        getDAO().callBatchTasks(() -> {
            for (M model : models) {
                save(model);
            }
            return true;
        });
    }

    /**
     * get model by primary keys
     *
     * @param id -- primary keys
     * @return models that have primary key id or null if none
     */
    @Nullable
    public M getById(P id) {
        return getDAO().queryForId(id);
    }

    /**
     * clear table
     */
    public void truncate() throws Exception {
        try {
            if (getDAO().isTableExists()) {
                TableUtils.dropTable(getDAO(), true);
            }
            TableUtils.createTable(getDAO().getConnectionSource(), getModelClass());
        } catch (SQLException e) {
            throw new Exception("Failed to clear table", e);
        }
    }

    public long countAll() {
        return getDAO().countOf();
    }

    /**
     * delete by id
     */
    public void deleteById(P pk) {
        getDAO().deleteById(pk);
    }

    public List<M> getAll() throws Exception {
        try {
            return getDAO().queryForAll();
        }catch (Exception e){
            throw new Exception("SQL ERROR!");
        }
    }

    public boolean isTableExists() {
        return getDAO().isTableExists();
    }
}
