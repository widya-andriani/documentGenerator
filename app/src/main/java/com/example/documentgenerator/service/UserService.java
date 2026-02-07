package com.example.documentgenerator.service;

import static com.example.documentgenerator.utils.Constant.OBJ_USER_DAO;

import com.example.documentgenerator.model.User;
import com.example.documentgenerator.model.db.UserDAO;

public class UserService extends BaseService{

    public static final String PROCESS_DELETE_USER = "deleteUser";
    public static final String PROCESS_SAVE_USER = "saveUser";
    public static final String PROCESS_COUNT_USER = "countUser";

    private String currentProcess;
    private OnCountUser onCountUser;
    private User user;

    public String getCurrentProcess() {
        return currentProcess;
    }

    public UserService setCurrentProcess(String currentProcess) {
        this.currentProcess = currentProcess;
        return this;
    }

    public User getUser() {
        return user;
    }

    public UserService setUser(User user) {
        this.user = user;
        return this;
    }

    public OnCountUser getOnCountUser() {
        return onCountUser;
    }

    public UserService setOnCountUser(OnCountUser onCountUser) {
        this.onCountUser = onCountUser;
        return this;
    }

    public interface OnCountUser {
        void count(long result);
    }

    public void start() {
        String currentProcess = getCurrentProcess();
        if(PROCESS_DELETE_USER.equals(currentProcess)) delete();
        else if (PROCESS_SAVE_USER.equals(currentProcess)) save(getUser());
        else if (PROCESS_COUNT_USER.equals(currentProcess)) onCount();
    }

    protected long countUser() {
        try {
            UserDAO dao = (UserDAO) getObject(OBJ_USER_DAO);
            return dao.countAll();
        } catch (Exception e) {
            showErrorDialog(e);
        }
        return 0;
    }


    protected void save(User user) {
        try {
            if(user == null) return;
            UserDAO dao = (UserDAO) getObject(OBJ_USER_DAO);
            dao.save(user);
        } catch (Exception e) {
            showErrorDialog(e);
        }
    }

    protected void delete() {
        try {
            UserDAO dao = (UserDAO) getObject(OBJ_USER_DAO);
            dao.truncate();
        } catch (Exception e) {
            showErrorDialog(e);
        }
    }

    protected void onCount() {
        OnCountUser callback = getOnCountUser();
        if(callback != null) {
            runOnUiThread(() -> callback.count(countUser()));
        }
    }





}
