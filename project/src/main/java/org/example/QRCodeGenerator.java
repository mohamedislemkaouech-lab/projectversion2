package org.example;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * Simplified QR Code Generator
 */
public class QRCodeGenerator {

    public void generateQRToFile(String data, String filename) throws Exception {
        System.out.println("🎯 Generating QR code: " + filename);

        QRCodeWriter writer = new QRCodeWriter();
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.MARGIN, 1);

        BitMatrix matrix = writer.encode(data, BarcodeFormat.QR_CODE, 400, 400, hints);
        BufferedImage image = MatrixToImageWriter.toBufferedImage(matrix);

        ImageIO.write(image, "PNG", new File(filename));

        System.out.println("✅ QR code saved: " + filename);

        // Show preview
        showPreview(image, data);
    }

    private void showPreview(BufferedImage image, String data) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("QR Code Preview");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

            JPanel panel = new JPanel(new BorderLayout(10, 10));
            panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            JLabel imageLabel = new JLabel(new ImageIcon(image));
            panel.add(imageLabel, BorderLayout.CENTER);

            JTextArea textArea = new JTextArea("Data: " +
                    (data.length() > 100 ? data.substring(0, 100) + "..." : data));
            textArea.setEditable(false);
            textArea.setBackground(new Color(240, 240, 240));
            textArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            panel.add(new JScrollPane(textArea), BorderLayout.SOUTH);

            frame.add(panel);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    public void generateTestQR() {
        try {
            System.out.println("\n" + "=".repeat(50));
            System.out.println("🎯 GENERATING TEST QR CODES");
            System.out.println("=".repeat(50));

            // Test QR 1: Google
            generateQRToFile("https://www.google.com", "test-google.png");

            // Test QR 2: Local server
            generateQRToFile("http://localhost:8080", "test-server.png");

            // Test QR 3: Login URL
            String loginUrl = "http://localhost:8080/login?user=test&token=TEST123";
            generateQRToFile(loginUrl, "test-login.png");

            System.out.println("\n✅ All test QR codes generated!");
            System.out.println("📱 Transfer .png files to phone and scan!");

        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
}