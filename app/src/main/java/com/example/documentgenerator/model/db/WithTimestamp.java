package com.example.documentgenerator.model.db;

import java.util.Date;

public interface WithTimestamp {
    Date getChangedTimestamp();

    void setChangedTimestamp(Date date);
}
