package com.example.practica9;

import android.content.Context;

import java.util.ArrayList;

public interface VolleyCallBack {
    void onSuccess(Context context, ArrayList<Monumento> monumentos);

    void onError(Context context, String mensaje);
}
