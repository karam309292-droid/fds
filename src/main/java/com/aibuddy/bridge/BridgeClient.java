package com.aibuddy.bridge;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Yapay zeka uygulamasına (Node) satır tabanlı JSON ile bağlanır: her satır bir JSON nesnesi.
 * Bağlantı kopunca 3 saniyede bir yeniden dener.
 */
public final class BridgeClient {
    private static final String HOST = System.getProperty("aibuddy.host", "127.0.0.1");
    private static final int PORT = Integer.getInteger("aibuddy.port", 25570);

    private static final ConcurrentLinkedQueue<JsonObject> inbox = new ConcurrentLinkedQueue<>();
    private static final LinkedBlockingQueue<String> outbox = new LinkedBlockingQueue<>(200);
    private static volatile boolean connected = false;

    private BridgeClient() {}

    public static boolean isConnected() { return connected; }

    public static JsonObject pollCommand() { return inbox.poll(); }

    public static void send(JsonObject o) {
        if (!connected) return;
        // Kuyruk doluysa en eskiyi at (durum bilgisi zaten sürekli yenileniyor)
        while (!outbox.offer(o.toString())) outbox.poll();
    }

    public static void start() {
        Thread t = new Thread(BridgeClient::loop, "aibuddy-bridge");
        t.setDaemon(true);
        t.start();
    }

    private static void loop() {
        while (true) {
            try (Socket socket = new Socket()) {
                socket.connect(new InetSocketAddress(HOST, PORT), 2000);
                socket.setTcpNoDelay(true);
                outbox.clear();
                inbox.clear();
                connected = true;

                Thread writer = new Thread(() -> writeLoop(socket), "aibuddy-bridge-writer");
                writer.setDaemon(true);
                writer.start();

                JsonObject hello = new JsonObject();
                hello.addProperty("t", "hello");
                hello.addProperty("mod", "aibuddy-bridge");
                hello.addProperty("version", "0.1.0");
                hello.addProperty("baritone", BaritoneBridge.isPresent());
                outbox.offer(hello.toString());

                BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                String line;
                while ((line = reader.readLine()) != null) {
                    try {
                        inbox.add(JsonParser.parseString(line).getAsJsonObject());
                    } catch (Exception ignored) { }
                }
            } catch (Exception ignored) {
                // sunucu kapalı: sessizce yeniden dene
            }
            connected = false;
            try { Thread.sleep(3000); } catch (InterruptedException e) { return; }
        }
    }

    private static void writeLoop(Socket socket) {
        try {
            OutputStream out = socket.getOutputStream();
            while (!socket.isClosed() && connected) {
                String line = outbox.poll(500, TimeUnit.MILLISECONDS);
                if (line == null) continue;
                out.write((line + "\n").getBytes(StandardCharsets.UTF_8));
                out.flush();
            }
        } catch (Exception ignored) {
            // okuma tarafı bağlantıyı yeniler
        }
    }
}
