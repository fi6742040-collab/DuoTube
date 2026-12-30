package com.duotube;

import android.app.*;
import android.content.*;
import android.media.AudioManager;
import android.view.KeyEvent;
import android.os.*;
import java.io.*;
import java.net.*;
import java.util.*;

public class HostService extends Service {
    static final int PORT = 47821;
    volatile boolean running;
    ServerSocket server;
    String pin;

    public void onCreate() {
        super.onCreate();
        pin = String.format(Locale.US, "%06d", new Random().nextInt(1000000));
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel("duotube", "DuoTube Server", NotificationManager.IMPORTANCE_LOW);
            ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(channel);
            Notification n = new Notification.Builder(this, "duotube")
                .setContentTitle("DuoTube Server is running")
                .setContentText("Pairing PIN: " + pin + " • Port " + PORT)
                .setSmallIcon(android.R.drawable.ic_media_play).build();
            startForeground(1, n);
        } else {
            Notification n = new Notification.Builder(this).setContentTitle("DuoTube Server is running")
                .setContentText("Pairing PIN: " + pin + " • Port " + PORT)
                .setSmallIcon(android.R.drawable.ic_media_play).build();
            startForeground(1, n);
        }
        running = true;
        new Thread(() -> serve()).start();
    }

    void serve() {
        try {
            server = new ServerSocket(PORT);
            while (running) {
                final Socket client = server.accept();
                new Thread(() -> handle(client)).start();
            }
        } catch (Exception ignored) {}
    }

    void handle(Socket client) {
        try {
            BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
            BufferedWriter out = new BufferedWriter(new OutputStreamWriter(client.getOutputStream()));
            String line = in.readLine();
            if (line == null || !line.equals("PAIR|" + pin)) {
                out.write("DENIED\n"); out.flush(); client.close(); return;
            }
            out.write("PAIRED\n"); out.flush();
            while ((line = in.readLine()) != null) {
                if (line.startsWith("CMD|")) {
                    dispatch(line.substring(4));
                    out.write("OK\n"); out.flush();
                }
            }
        } catch (Exception ignored) {
        } finally { try { client.close(); } catch (Exception ignored) {} }
    }

    void dispatch(String command) {
        int key = -1;
        if ("PLAY".equals(command) || "PAUSE".equals(command)) key = KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE;
        else if ("NEXT".equals(command)) key = KeyEvent.KEYCODE_MEDIA_NEXT;
        else if ("PREVIOUS".equals(command)) key = KeyEvent.KEYCODE_MEDIA_PREVIOUS;
        if (key != -1) {
            AudioManager audio = (AudioManager)getSystemService(AUDIO_SERVICE);
            audio.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, key));
            audio.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, key));
        }
    }

    public int onStartCommand(Intent intent, int flags, int startId) { return START_STICKY; }
    public void onDestroy() {
        running = false;
        try { if (server != null) server.close(); } catch (Exception ignored) {}
        stopForeground(true);
        super.onDestroy();
    }
    public IBinder onBind(Intent intent) { return null; }
}
