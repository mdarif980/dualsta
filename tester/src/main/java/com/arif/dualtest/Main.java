package com.arif.dualtest;

import android.app.Activity;
import android.net.*;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiNetworkSpecifier;
import android.os.Bundle;
import android.widget.*;

public class Main extends Activity {
    private TextView log;
    private ConnectivityManager cm;
    private ConnectivityManager.NetworkCallback cb;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        cm = getSystemService(ConnectivityManager.class);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(40, 160, 40, 40);
        button(box, "Request 2nd Wi-Fi (5 GHz)", ScanResult.WIFI_BAND_5_GHZ);
        button(box, "Request 2nd Wi-Fi (2.4 GHz)", ScanResult.WIFI_BAND_24_GHZ);
        log = new TextView(this);
        log.setTextSize(16);
        box.addView(log);
        setContentView(box);
    }

    private void button(LinearLayout box, String text, int band) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setOnClickListener(v -> request(band));
        box.addView(btn);
    }

    private void release() {
        if (cb == null) return;
        try { cm.unregisterNetworkCallback(cb); } catch (Exception ignored) { }
        cb = null;
    }

    private void say(String s) {
        runOnUiThread(() -> log.append(s + "\n"));
    }

    private void request(int band) {
        release();
        log.setText("Requesting...\n");
        cb = new ConnectivityManager.NetworkCallback() {
            @Override public void onAvailable(Network n) { say("Available: " + n); }
            @Override public void onLinkPropertiesChanged(Network n, LinkProperties lp) {
                say("Interface: " + lp.getInterfaceName());
            }
            @Override public void onLost(Network n) { say("Lost"); }
            @Override public void onUnavailable() { say("Unavailable"); }
        };
        try {
            NetworkRequest req = new NetworkRequest.Builder()
                    .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .setNetworkSpecifier(new WifiNetworkSpecifier.Builder().setBand(band).build())
                    .build();
            cm.requestNetwork(req, cb, 30000);
        } catch (Exception e) {
            say("Error: " + e);
        }
    }

    @Override
    protected void onDestroy() {
        release();
        super.onDestroy();
    }
}
