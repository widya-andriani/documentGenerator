package com.example.documentgenerator.view.dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Window;
import android.widget.TextView;

import com.example.documentgenerator.R;

import org.w3c.dom.Text;

public class ProgressDialog extends Dialog {

    private String nameSubTittle = "";
    private String type = "";

    private String getNameSubTittle() {
        return nameSubTittle;
    }

    private void setNameSubTittle(String nameSubTittle) {
        this.nameSubTittle = nameSubTittle;
    }

    private String getType() {
        return type;
    }

    private void setType(String type) {
        this.type = type;
    }

    public ProgressDialog(Context context, String subTittle, String title) {
        super(context, R.style.AlertDialog);
        setNameSubTittle(subTittle);
        setType(title);
    }

    public ProgressDialog(Context context) {
        super(context, R.style.AlertDialog);

    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_process);

        Window window = getWindow();
        if (window == null)
            return;

        initview();

        getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));

    }

    private void initview() {
        ((TextView) findViewById(R.id.tvTittle)).setText(getType());
        ((TextView) findViewById(R.id.tvSubTitle)).setText(getNameSubTittle());
    }
}
