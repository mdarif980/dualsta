package com.arif.dualtest;

import android.app.Activity;
import android.net.*;
import android.net.wifi.WifiNetworkSpecifier;
import android.os.Bundle;
import android.widget.*;
import java.net.HttpURLConnection;
import java.net.URL;

public class Main extends Activity {
    private TextView log;
    private EditText ssid, pass;
    private ConnectivityManager cm;
    private ConnectivityManager.NetworkCallback cb;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        cm = getSystemService(ConnectivityManager.class);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(40, 160, 40, 40);
        ssid = new EditText(this);
        ssid.setHint("2nd Wi-Fi name (exact)");
        box.addView(ssid);
        pass = new EditText(this);
        pass.setHint("2nd Wi-Fi password (WPA2)");
        pass.setInputType(129);
        box.addView(pass);
        Button btn = new Button(this);
        btn.setText("Connect 2nd Wi-Fi (local-only)");
        btn.setOnClickListener(v -> request());
        box.addView(btn);
        log = new TextView(this);
        log.setTextSize(16);
        box.addView(log);
        setContentView(box);
    }

    private void release() {
        if (cb == null) return;
        try { cm.unregisterNetworkCallback(cb); } catch (Exception ignored) { }
        cb = null;
    }

    private void say(String s) {
        runOnUiThread(() -> log.append(s + "\n"));
    }

    private void check(Network n) {
        new Thread(() -> {
            try {
                HttpURLConnection c = (HttpURLConnection) n.openConnection(
                        new URL("http://connectivitycheck.gstatic.com/generate_204"));
                c.setConnectTimeout(8000);
                c.setReadTimeout(8000);
                say("Internet on 2nd Wi-Fi: HTTP " + c.getResponseCode());
                c.disconnect();
            } catch (Exception e) {
                say("Internet check failed: " + e.getMessage());
            }
        }).start();
    }

    private void request() {
        release();
        log.setText("Requesting...\n");
        cb = new ConnectivityManager.NetworkCallback() {
            @Override public void onAvailable(Network n) { say("Available: " + n); check(n); }
            @Override public void onLinkPropertiesChanged(Network n, LinkProperties lp) {
                say("Interface: " + lp.getInterfaceName());
            }
            @Override public void onLost(Network n) { say("Lost"); }
            @Override public void onUnavailable() { say("Unavailable"); }
        };
        try {
            WifiNetworkSpecifier spec = new WifiNetworkSpecifier.Builder()
                    .setSsid(ssid.getText().toString())
                    .setWpa2Passphrase(pass.getText().toString())
                    .build();
            NetworkRequest req = new NetworkRequest.Builder()
                    .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                    .removeCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .setNetworkSpecifier(spec)
                    .build();
            cm.requestNetwork(req, cb, 60000);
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
