package org.example;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Simplified Web Server for Mobile Interface
 */
public class WebServer {

    private ServerSocket serverSocket;
    private boolean running = false;
    private AuthService authService = new AuthService();

    public void start(int port) {
        try {
            serverSocket = new ServerSocket(port);
            running = true;

            System.out.println("\n" + "=".repeat(50));
            System.out.println("🌐 WEB SERVER STARTED");
            System.out.println("=".repeat(50));
            System.out.println("Local:  http://localhost:" + port);
            System.out.println("Mobile: http://" + getLocalIP() + ":" + port);
            System.out.println("=".repeat(50));

            new Thread(this::handleConnections).start();

        } catch (IOException e) {
            System.out.println("❌ Port " + port + " busy, trying " + (port + 1));
            start(port + 1);
        }
    }

    private void handleConnections() {
        while (running) {
            try {
                Socket client = serverSocket.accept();
                new Thread(() -> handleRequest(client)).start();
            } catch (IOException e) {
                if (running) {
                    System.out.println("❌ Connection error: " + e.getMessage());
                }
            }
        }
    }

    private void handleRequest(Socket client) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
             PrintWriter out = new PrintWriter(client.getOutputStream(), true)) {

            String request = in.readLine();
            if (request == null) return;

            String[] parts = request.split(" ");
            if (parts.length < 2) return;

            String path = parts[1].split("\\?")[0];
            Map<String, String> params = parseQuery(parts[1]);

            System.out.println("📡 Request: " + path);

            if (path.equals("/") || path.equals("/index.html")) {
                serveHomePage(out);
            } else if (path.equals("/login")) {
                serveLoginPage(out, params);
            } else if (path.equals("/confirm")) {
                serveConfirmPage(out, params);
            } else if (path.equals("/success")) {
                serveSuccessPage(out, params);
            } else {
                serveHomePage(out);
            }

        } catch (Exception e) {
            System.out.println("❌ Request error: " + e.getMessage());
        } finally {
            try { client.close(); } catch (IOException e) {}
        }
    }

    private void serveHomePage(PrintWriter out) {
        String html = """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>QR Auth Mobile</title>
                <style>
                    body { 
                        font-family: -apple-system, BlinkMacSystemFont, sans-serif; 
                        padding: 20px; 
                        background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%);
                        min-height: 100vh;
                        color: white;
                    }
                    .container { 
                        max-width: 400px; 
                        margin: 40px auto; 
                        background: rgba(255, 255, 255, 0.1);
                        padding: 30px; 
                        border-radius: 20px;
                        backdrop-filter: blur(10px);
                    }
                    .button {
                        display: block;
                        width: 100%%;
                        padding: 15px;
                        margin: 10px 0;
                        background: #4CAF50;
                        color: white;
                        border: none;
                        border-radius: 10px;
                        font-size: 18px;
                        text-decoration: none;
                        text-align: center;
                    }
                </style>
            </head>
            <body>
                <div class="container">
                    <h1>🔐 Mobile Login</h1>
                    <p>Scan QR code or click below to login</p>
                    
                    <a href="/login?email=user@example.com" class="button">
                        📱 Login as User
                    </a>
                    
                    <a href="/login?email=admin@example.com" class="button">
                        👑 Login as Admin
                    </a>
                    
                    <p style="margin-top: 30px; font-size: 14px; opacity: 0.8;">
                        No password required!
                    </p>
                </div>
            </body>
            </html>
            """;

        sendResponse(out, html);
    }

    private void serveLoginPage(PrintWriter out, Map<String, String> params) {
        String email = params.getOrDefault("email", "user@example.com");

        String html = String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Login</title>
                <style>
                    body { 
                        font-family: -apple-system, BlinkMacSystemFont, sans-serif; 
                        padding: 20px; 
                        background: linear-gradient(135deg, #4CAF50 0%%, #45a049 100%%);
                        min-height: 100vh;
                        color: white;
                        text-align: center;
                    }
                    .card {
                        background: rgba(255, 255, 255, 0.2);
                        padding: 40px;
                        border-radius: 20px;
                        margin: 40px auto;
                        max-width: 400px;
                        backdrop-filter: blur(10px);
                    }
                </style>
            </head>
            <body>
                <div class="card">
                    <h1>✅ Login Successful!</h1>
                    <p>You are now logged in as:</p>
                    <h2>%s</h2>
                    <p>This page will close automatically...</p>
                </div>
                <script>
                    setTimeout(() => window.close(), 3000);
                </script>
            </body>
            </html>
            """, email);

        sendResponse(out, html);
    }

    private void serveConfirmPage(PrintWriter out, Map<String, String> params) {
        String session = params.get("session");
        String token = params.get("token");
        String email = params.get("email");

        boolean confirmed = authService.confirmSession(session, token);

        String html;
        if (confirmed) {
            html = String.format("""
                <!DOCTYPE html>
                <html>
                <head>
                    <meta http-equiv="refresh" content="0;url=/success?email=%s&method=QR">
                </head>
                <body>
                    <p>Confirming login...</p>
                </body>
                </html>
                """, java.net.URLEncoder.encode(email, "UTF-8"));
        } else {
            html = """
                <!DOCTYPE html>
                <html>
                <head><title>Error</title></head>
                <body>
                    <h1>❌ Confirmation Failed</h1>
                    <p>Invalid or expired session</p>
                </body>
                </html>
                """;
        }

        sendResponse(out, html);
    }

    private void serveSuccessPage(PrintWriter out, Map<String, String> params) {
        String email = params.getOrDefault("email", "user@example.com");
        String method = params.getOrDefault("method", "QR Code");

        // Generate the same success page
        String html = SuccessPage.createHTML(
                email.split("@")[0],
                email,
                method
        );

        sendResponse(out, html);
    }

    private Map<String, String> parseQuery(String fullPath) {
        Map<String, String> params = new HashMap<>();
        if (!fullPath.contains("?")) return params;

        String query = fullPath.substring(fullPath.indexOf('?') + 1);
        for (String pair : query.split("&")) {
            String[] keyValue = pair.split("=");
            if (keyValue.length == 2) {
                try {
                    params.put(
                            java.net.URLDecoder.decode(keyValue[0], "UTF-8"),
                            java.net.URLDecoder.decode(keyValue[1], "UTF-8")
                    );
                } catch (Exception e) {
                    // Ignore
                }
            }
        }
        return params;
    }

    private void sendResponse(PrintWriter out, String html) {
        out.println("HTTP/1.1 200 OK");
        out.println("Content-Type: text/html; charset=UTF-8");
        out.println("Content-Length: " + html.getBytes(StandardCharsets.UTF_8).length);
        out.println("Connection: close");
        out.println();
        out.println(html);
    }

    private String getLocalIP() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            return "192.168.1.100";
        }
    }

    public void stop() {
        running = false;
        try {
            if (serverSocket != null) {
                serverSocket.close();
            }
        } catch (IOException e) {
            // Ignore
        }
    }
}