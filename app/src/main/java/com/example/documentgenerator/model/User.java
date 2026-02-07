package com.example.documentgenerator.model;

import com.example.documentgenerator.model.db.WithTimestamp;
import com.example.documentgenerator.utils.Constant;
import com.example.documentgenerator.utils.DateUtils;
import com.j256.ormlite.field.DatabaseField;

import java.util.Date;

public class User implements WithTimestamp {

    public static final String FIELD_ID = Constant.ID;

    @DatabaseField(columnName = FIELD_ID, canBeNull = false, generatedId = true)
    private Integer id;

    @DatabaseField(columnName = Constant.CHANGED_TIMESTAMP, canBeNull = false)
    private long changedTimestamp;

    @DatabaseField(columnName = "email")
    private String email;

    @DatabaseField(columnName = "password")
    private String password;

    public long getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public Date getChangedTimestamp() {
        return DateUtils.unpackLong(changedTimestamp);
    }

    public void setChangedTimestamp(Date changedTimestamp) {
        this.changedTimestamp = DateUtils.packAsLong(changedTimestamp);
    }
}
