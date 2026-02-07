package com.example.documentgenerator.model.db;


import com.example.documentgenerator.db.DAO;
import com.example.documentgenerator.db.Database;
import com.example.documentgenerator.model.User;

import java.sql.SQLException;

public class UserDAO extends DAO<User, Integer> {

    public UserDAO(Database database) {
        super(database, User.class);
    }

}
