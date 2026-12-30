package com.duotube;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.wifi.WifiManager;
import android.text.format.Formatter;
import android.view.Gravity;
import android.widget.*;
import java.io.*;
import java.net.*;

public class MainActivity extends Activity {
    EditText ip, pin;
    TextView status;
    Socket socket;
    BufferedWriter writer;

    public void onCreate(Bundle state) {
        super.onCreate(state);
        showHome();
    }

    LinearLayout page(String heading) {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(22, 30, 22, 22);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView title = new TextView(this);
        title.setText(heading);
        title.setTextSize(28);
        title.setGravity(Gravity.CENTER);
        root.addView(title);
        return root;
    }

    Button button(LinearLayout root, String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        root.addView(b);
        b.setOnClickListener(v -> action.run());
        return b;
    }

    void showHome() {
        LinearLayout root = page("DuoTube");
        TextView info = new TextView(this);
        info.setText("Install this same app on both phones.\nChoose Server Mode on one phone and Controller Mode on the other.");
        info.setTextSize(16);
        info.setPadding(0, 24, 0, 24);
        root.addView(info);
        button(root, "SERVER MODE", () -> showServer());
        button(root, "CONTROLLER MODE", () -> showController());
        setContentView(root);
    }

    void showServer() {
        LinearLayout root = page("DuoTube • Server Mode");
        TextView info = new TextView(this);
        String address = "IP address unavailable";
        try {
            WifiManager wm = (WifiManager)getApplicationContext().getSystemService(WIFI_SERVICE);
            address = Formatter.formatIpAddress(wm.getConnectionInfo().getIpAddress());
        } catch (Exception ignored) {}
        info.setText("Connect both phones to the same Wi-Fi network or hotspot.\n\nServer IP: " + address + "\nPort: 47821\n\nTap Start Server. Your pairing PIN will appear in the server notification.");
        info.setTextSize(16);
        info.setPadding(0, 24, 0, 24);
        root.addView(info);
        button(root, "START SERVER", () -> {
            Intent i = new Intent(this, HostService.class);
            if (android.os.Build.VERSION.SDK_INT >= 26) startForegroundService(i); else startService(i);
            Toast.makeText(this, "DuoTube Server started", Toast.LENGTH_LONG).show();
        });
        button(root, "OPEN YOUTUBE", () -> {
            Intent i = getPackageManager().getLaunchIntentForPackage("com.google.android.youtube");
            if (i != null) startActivity(i); else Toast.makeText(this, "YouTube is not installed", Toast.LENGTH_LONG).show();
        });
        button(root, "STOP SERVER", () -> stopService(new Intent(this, HostService.class)));
        button(root, "BACK", () -> showHome());
        setContentView(root);
    }

    void showController() {
        LinearLayout root = page("DuoTube • Controller Mode");
        ip = new EditText(this); ip.setSingleLine(true); ip.setHint("Server phone IP address"); root.addView(ip);
        pin = new EditText(this); pin.setSingleLine(true); pin.setInputType(2); pin.setHint("6-digit pairing PIN"); root.addView(pin);
        status = new TextView(this); status.setText("Connect both phones to the same Wi-Fi network or hotspot, then tap Connect."); status.setPadding(0, 16, 0, 16); root.addView(status);
        button(root, "CONNECT", () -> connect());
        button(root, "PREVIOUS", () -> send("CMD|PREVIOUS"));
        button(root, "PLAY / PAUSE", () -> send("CMD|PLAY"));
        button(root, "NEXT", () -> send("CMD|NEXT"));
        button(root, "BACK", () -> showHome());
        setContentView(root);
    }

    void connect() {
        final String host = ip.getText().toString().trim();
        final String code = pin.getText().toString().trim();
        status.setText("Connecting...");
        new Thread(() -> {
            try {
                Socket s = new Socket();
                s.connect(new InetSocketAddress(host, 47821), 5000);
                BufferedReader reader = new BufferedReader(new InputStreamReader(s.getInputStream()));
                BufferedWriter w = new BufferedWriter(new OutputStreamWriter(s.getOutputStream()));
                w.write("PAIR|" + code + "\n"); w.flush();
                String reply = reader.readLine();
                if (reply != null && reply.startsWith("PAIRED")) {
                    socket = s; writer = w;
                    runOnUiThread(() -> status.setText("Connected. Media controls are ready."));
                } else {
                    s.close(); runOnUiThread(() -> status.setText("Incorrect PIN or server is not running."));
                }
            } catch (Exception e) {
                runOnUiThread(() -> status.setText("Connection failed. Check the IP address, PIN, and Wi-Fi."));
            }
        }).start();
    }

    void send(String command) {
        new Thread(() -> {
            try {
                if (writer != null) { writer.write(command + "\n"); writer.flush(); }
                else runOnUiThread(() -> status.setText("Connect first."));
            } catch (Exception e) {
                runOnUiThread(() -> status.setText("Connection lost. Please connect again."));
            }
        }).start();
    }

    protected void onDestroy() {
        try { if (socket != null) socket.close(); } catch (Exception ignored) {}
        super.onDestroy();
    }
}
