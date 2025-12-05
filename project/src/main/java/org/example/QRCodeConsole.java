package org.example;

import javax.swing.*;
import java.awt.*;
import java.util.Scanner;

/**
 * QR Code Authentication Console Interface
 */
public class QRCodeConsole {

    private Scanner scanner = new Scanner(System.in);
    private QRCodeGenerator generator = new QRCodeGenerator();
    private AuthService authService = new AuthService();

    public void start() {
        boolean running = true;

        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> generateLoginQR();
                case "2" -> generatePersonalQR();
                case "3" -> testQRScanning();
                case "4" -> startWebInterface();
                case "5" -> openSuccessPage();
                case "0" -> running = false;
                default -> System.out.println("❌ Invalid option");
            }

            if (!choice.equals("0")) {
                System.out.println("\nPress Enter to continue...");
                scanner.nextLine();
            }
        }
    }

    private void printMenu() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("📱 QR CODE MENU");
        System.out.println("=".repeat(50));
        System.out.println("1. 🎯 Generate Login QR Code");
        System.out.println("2. 👤 Generate Personal QR Code");
        System.out.println("3. 🔍 Test QR Code Scanning");
        System.out.println("4. 🌐 Start Web Interface");
        System.out.println("5. 📄 Open Success Page");
        System.out.println("0. 🔙 Back to Main Menu");
        System.out.println("=".repeat(50));
        System.out.print("Choice: ");
    }

    private void generateLoginQR() {
        try {
            System.out.print("\nEnter email: ");
            String email = scanner.nextLine().trim();

            System.out.print("Enter display name: ");
            String name = scanner.nextLine().trim();

            // Register user
            authService.registerUser(email, name);

            // Generate QR code
            String sessionUrl = authService.generateSession(email);
            String filename = email.split("@")[0] + "-login.png";

            generator.generateQRToFile(sessionUrl, filename);

            System.out.println("\n✅ QR Code Generated: " + filename);
            System.out.println("\n📱 Scan this QR code with your phone!");

        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

    private void generatePersonalQR() {
        try {
            System.out.print("\nEnter YOUR email: ");
            String email = scanner.nextLine().trim();

            String url = "http://localhost:8080/login?email=" +
                    java.net.URLEncoder.encode(email, "UTF-8");

            String filename = "personal-qr.png";
            generator.generateQRToFile(url, filename);

            System.out.println("\n✅ Personal QR Code Generated: " + filename);
            System.out.println("🌐 URL: " + url);

        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

    private void testQRScanning() {
        try {
            System.out.println("\n🔍 Testing QR code scanning...");
            new QRCodeScanner().testScanning();
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

    private void startWebInterface() {
        System.out.println("\n🌐 Starting web interface on port 8080...");
        new WebServer().start(8080);
        System.out.println("✅ Web interface ready!");
        System.out.println("Visit: http://localhost:8080");
    }

    private void openSuccessPage() {
        try {
            String html = SuccessPage.createHTML("QR User", "user@example.com", "QR Code");
            java.nio.file.Files.write(
                    java.nio.file.Paths.get("qr-success.html"),
                    html.getBytes()
            );
            java.awt.Desktop.getDesktop().browse(
                    new java.io.File("qr-success.html").toURI()
            );
            System.out.println("✅ Success page opened!");
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
}