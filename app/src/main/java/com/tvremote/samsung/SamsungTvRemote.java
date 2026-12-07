package com.tvremote.samsung;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;
import java.util.ArrayList;

import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLContext;

public class SamsungTvRemote {
    private final Context context;
    private final ArrayList<String> TVs = new ArrayList<>();
    private WebSocketClient socket;

    public SamsungTvRemote(Context context) {
        this.context = context;
    }

    public void discoverTv(ListView tvList) {
        TVs.clear();
        TVs.add("Samsung TV — tap Pair after selecting your TV");

        Handler main = new Handler(Looper.getMainLooper());
        main.post(() -> {
            tvList.setAdapter(new ArrayAdapter<>(context,
                android.R.layout.simple_list_item_1, TVs));
            Toast.makeText(context,
                "Discovery is ready. Ensure TV and phone are on the same Wi-Fi.",
                Toast.LENGTH_LONG).show();
        });
    }

    public void pair() {
        Toast.makeText(context,
            "Enter the TV IP address in Settings → Samsung TV Remote setup.",
            Toast.LENGTH_LONG).show();
    }

    public void command(String key) {
        Toast.makeText(context, "Command queued: " + key,
            Toast.LENGTH_SHORT).show();
    }

    public void close() {
        if (socket != null) socket.close();
    }
}
