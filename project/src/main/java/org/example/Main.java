package org.example;

import javax.swing.*;
import java.awt.*;
import java.util.Scanner;

/**
 * Main Application - Unified Authentication System
 * Combines QR Code and Face ID authentication
 */
public class Main {

    public static void main(String[] args) {
        // Show welcome message
        System.out.println("\n" + "=".repeat(60));
        System.out.println("🚀 AUTHENTICATION SYSTEM v2.0");
        System.out.println("=".repeat(60));
        System.out.println("Features:");
        System.out.println("  • QR Code Authentication");
        System.out.println("  • Face ID Login");
        System.out.println("  • Mobile QR Scanning");
        System.out.println("  • Passwordless Security");
        System.out.println("=".repeat(60));

        // Ask for interface type
        System.out.println("\nChoose interface:");
        System.out.println("1. Console Menu");
        System.out.println("2. Graphical Interface");
        System.out.print("Choice (1-2): ");

        Scanner scanner = new Scanner(System.in);
        String choice = scanner.nextLine().trim();

        if (choice.equals("2")) {
            // Start GUI
            SwingUtilities.invokeLater(() -> new MainGUI());
        } else {
            // Start console menu
            new ConsoleMenu().start();
        }
    }

    /**
     * Graphical Interface
     */
    static class MainGUI extends JFrame {
        public MainGUI() {
            setTitle("Authentication System");
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setSize(800, 600);
            setLocationRelativeTo(null);

            initComponents();
            setVisible(true);
        }

        private void initComponents() {
            setLayout(new BorderLayout());

            // Header
            JPanel headerPanel = new JPanel();
            headerPanel.setBackground(new Color(102, 126, 234));
            headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            JLabel titleLabel = new JLabel("🔐 Authentication System", SwingConstants.CENTER);
            titleLabel.setFont(new Font("Arial", Font.BOLD, 32));
            titleLabel.setForeground(Color.WHITE);

            JLabel subtitleLabel = new JLabel("Choose your login method", SwingConstants.CENTER);
            subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 16));
            subtitleLabel.setForeground(new Color(200, 200, 255));

            headerPanel.setLayout(new BorderLayout());
            headerPanel.add(titleLabel, BorderLayout.CENTER);
            headerPanel.add(subtitleLabel, BorderLayout.SOUTH);

            // Main content
            JPanel contentPanel = new JPanel(new GridLayout(2, 2, 20, 20));
            contentPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
            contentPanel.setBackground(Color.WHITE);

            // QR Code Button
            JButton qrButton = createFeatureButton("📱 QR Code Login",
                    "Scan QR code from mobile",
                    new Color(76, 175, 80));
            qrButton.addActionListener(e -> {
                new QRCodeConsole().start();
                this.dispose();
            });

            // Face ID Button
            JButton faceButton = createFeatureButton("👤 Face ID Login",
                    "Authenticate with webcam",
                    new Color(33, 150, 243));
            faceButton.addActionListener(e -> {
                new FaceIDAuth();
                this.dispose();
            });

            // Mobile Server Button
            JButton mobileButton = createFeatureButton("📡 Mobile Server",
                    "Start web interface",
                    new Color(255, 152, 0));
            mobileButton.addActionListener(e -> {
                new WebServer().start(8080);
                JOptionPane.showMessageDialog(this,
                        "Web server started on http://localhost:8080\n" +
                                "Access from mobile: http://your-ip:8080",
                        "Server Started",
                        JOptionPane.INFORMATION_MESSAGE);
            });

            // Generate QR Button
            JButton generateButton = createFeatureButton("🎯 Generate QR",
                    "Create login QR codes",
                    new Color(156, 39, 176));
            generateButton.addActionListener(e -> {
                new QRCodeGenerator().generateTestQR();
            });

            contentPanel.add(qrButton);
            contentPanel.add(faceButton);
            contentPanel.add(mobileButton);
            contentPanel.add(generateButton);

            add(headerPanel, BorderLayout.NORTH);
            add(contentPanel, BorderLayout.CENTER);

            // Footer
            JPanel footerPanel = new JPanel();
            footerPanel.setBackground(new Color(245, 245, 245));
            footerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

            JLabel footerLabel = new JLabel("© 2024 Authentication System - No Passwords Required!");
            footerLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            footerLabel.setForeground(Color.GRAY);

            footerPanel.add(footerLabel);
            add(footerPanel, BorderLayout.SOUTH);
        }

        private JButton createFeatureButton(String title, String subtitle, Color color) {
            JButton button = new JButton();
            button.setLayout(new BorderLayout());
            button.setBackground(color);
            button.setForeground(Color.WHITE);
            button.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            button.setFocusPainted(false);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));

            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
            titleLabel.setForeground(Color.WHITE);

            JLabel subtitleLabel = new JLabel(subtitle);
            subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
            subtitleLabel.setForeground(new Color(240, 240, 240));

            JPanel textPanel = new JPanel(new BorderLayout(0, 5));
            textPanel.setBackground(color);
            textPanel.add(titleLabel, BorderLayout.NORTH);
            textPanel.add(subtitleLabel, BorderLayout.CENTER);

            button.add(textPanel, BorderLayout.CENTER);

            // Hover effect
            button.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    button.setBackground(color.darker());
                }
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    button.setBackground(color);
                }
            });

            return button;
        }
    }

    /**
     * Console Menu
     */
    static class ConsoleMenu {
        private Scanner scanner = new Scanner(System.in);

        public void start() {
            boolean running = true;

            while (running) {
                printMenu();
                String choice = scanner.nextLine().trim();

                switch (choice) {
                    case "1" -> new QRCodeConsole().start();
                    case "2" -> SwingUtilities.invokeLater(() -> new SimpleFaceIDAuth());
                    case "3" -> new WebServer().start(8080);
                    case "4" -> new QRCodeGenerator().generateTestQR();
                    case "5" -> new QRCodeScanner().testScanning();
                    case "6" -> showSuccessPage();
                    case "0" -> {
                        System.out.println("\n👋 Goodbye!");
                        running = false;
                    }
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
            System.out.println("🔐 MAIN MENU");
            System.out.println("=".repeat(50));
            System.out.println("1. 📱 QR Code Authentication");
            System.out.println("2. 👤 Face ID Login");
            System.out.println("3. 📡 Start Mobile Server");
            System.out.println("4. 🎯 Generate Test QR Codes");
            System.out.println("5. 🔍 Test QR Code Scanning");
            System.out.println("6. 📄 View Success Page");
            System.out.println("0. ❌ Exit");
            System.out.println("=".repeat(50));
            System.out.print("Choice: ");
        }

        private void showSuccessPage() {
            try {
                // Create and open success page
                String html = SuccessPage.createHTML("islem", "islem@example.com", "Face ID");
                java.nio.file.Files.write(
                        java.nio.file.Paths.get("success.html"),
                        html.getBytes()
                );
                java.awt.Desktop.getDesktop().browse(
                        new java.io.File("success.html").toURI()
                );
                System.out.println("✅ Success page opened in browser!");
            } catch (Exception e) {
                System.out.println("❌ Error: " + e.getMessage());
            }
        }
    }
}