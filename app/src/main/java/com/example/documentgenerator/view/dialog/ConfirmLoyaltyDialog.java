package com.example.documentgenerator.view.dialog;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.RemoteException;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;

import com.example.documentgenerator.R;

import java.util.ArrayList;
import java.util.HashMap;

import id.co.yokkepaymentservice.aidl.Option;

public class ConfirmLoyaltyDialog extends Dialog{

    private Dialog dialog;
    private Context mContext;
    private Button btnPoint;
    private LinearLayout btnSkip;
    private TextView tvTitle;
    protected static final String POINT_TYPE = "pointType";

    @SuppressLint("MissingInflatedId")
    public ConfirmLoyaltyDialog(Context context, String title, String[] points, Option loyaltyRedemptionUse) {
        super(context, R.style.AlertDialog);
        dialog = new Dialog(context);
        mContext = context;

        View view = LayoutInflater.from(mContext).inflate(R.layout.dialog_confirm_loyalty, null);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(view);
        dialog.setCancelable(false);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        btnPoint = view.findViewById(R.id.btn_point);
        btnSkip = view.findViewById(R.id.btn_skip);

        ArrayList<HashMap<String, String>> loyaltyList = new ArrayList<>();
        for (String point : points) {
            HashMap<String, String> map = new HashMap<>();
            if (point != null) {
                map.put(POINT_TYPE, point);
                loyaltyList.add(map);
            }
        }

        String[] texts = {POINT_TYPE};
        int[] ids = {R.id.btn_point};

        ListAdapter adapterDisplay = new SimpleAdapter(
                context, loyaltyList,
                R.layout.layout_list_point, texts, ids) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View viewDisplay = super.getView(position, convertView, parent);
                Button content = viewDisplay.findViewById(R.id.btn_point);
                content.setOnClickListener(l -> {
                    try {
                        loyaltyRedemptionUse.set(position);
                        dialog.dismiss();
                    } catch (RemoteException e) {
                        e.printStackTrace();
                    }
                });
                return viewDisplay;
            }
        };

        ListView lvDisplay = view.findViewById(R.id.list_loyalty_content);
        lvDisplay.setAdapter(adapterDisplay);

        tvTitle = view.findViewById(R.id.tv_title);
        tvTitle.setText(title);
    }

    public void setOnSkipClickListener(View.OnClickListener listener) {
        btnSkip.setOnClickListener(listener);
    }

    public void setOnPointClickListener(View.OnClickListener listener) {
        //btnPoint.setOnClickListener(listener);
    }

    public void show() {
        if (!dialog.isShowing()) dialog.show();
    }

    public void dismiss() {
        if (dialog.isShowing()) dialog.dismiss();
    }
}
