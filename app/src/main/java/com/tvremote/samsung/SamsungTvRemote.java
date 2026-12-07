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
import java.util.UUID;

import javax.net.ssl.SSLContext;

public class SamsungTvRemote {
    private final Context context;
    private final ArrayList<String> tvs = new ArrayList<>();
    private WebSocketClient socket;
    private String tvIp;

    public SamsungTvRemote(Context context) {
        this.context = context;
    }

    public void discoverTv(ListView tvList) {
        tvs.clear();
        tvs.add("Enter a TV IP address, then tap Pair");
        updateList(tvList);
        Toast.makeText(context,
            "Enter the TV IP address shown in TV Settings → General → Network",
            Toast.LENGTH_LONG).show();
    }

    public void pair(String ip) {
        if (ip == null || ip.trim().isEmpty()) {
            Toast.makeText(context, "Enter the TV IP address first", Toast.LENGTH_SHORT).show();
            return;
        }

        tvIp = ip.trim();
        close();

        try {
            String name = UUID.nameUUIDFromBytes("Samsung TV Remote".getBytes()).toString();
            URI uri = new URI("wss://" + tvIp + ":8002/api/v2/channels/samsung.remote.control?name="
                + java.net.URLEncoder.encode(name, "UTF-8"));

            socket = new WebSocketClient(uri) {
                @Override
                public void onOpen(ServerHandshake handshake) {
                    toast("Connected and ready to control the TV");
                }

                @Override
                public void onMessage(String message) {
                    if (message.contains("unregistered")) {
                        toast("Accept the pairing request on the TV");
                    }
                }

                @Override
                public void onClose(int code, String reason, boolean remote) {
                    toast("TV connection closed");
                }

                @Override
                public void onError(Exception error) {
                    toast("Could not connect. Check the IP and TV network settings.");
                }
            };

            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, null, null);
            socket.setSocketFactory(sslContext.getSocketFactory());
            socket.connect();
        } catch (Exception error) {
            toast("Invalid TV address or connection error");
        }
    }

    public void command(String key) {
        if (socket == null || !socket.isOpen()) {
            toast("Pair with the TV before sending commands");
            return;
        }

        String json = "{\"method\":\"ms.remote.control\",\"params\":{\"Cmd\":\"Click\","
            + "\"DataOfCmd\":\"" + key + "\",\"Option\":\"false\",\"TypeOfRemote\":\"SendRemoteKey\"}}";
        socket.send(json);
    }

    public void close() {
        if (socket != null && !socket.isClosed()) socket.close();
    }

    private void updateList(ListView tvList) {
        new Handler(Looper.getMainLooper()).post(() -> tvList.setAdapter(
            new ArrayAdapter<>(context, android.R.layout.simple_list_item_1, tvs)));
    }

    private void toast(String text) {
        new Handler(Looper.getMainLooper()).post(() ->
            Toast.makeText(context, text, Toast.LENGTH_LONG).show());
    }
}
