package org.example;

import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;

import javax.imageio.ImageIO;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * Simplified QR Code Scanner
 */
public class QRCodeScanner {

    public String scanFromFile(String filename) throws Exception {
        System.out.println("🔍 Scanning QR code: " + filename);

        BufferedImage image = ImageIO.read(new File(filename));
        LuminanceSource source = new BufferedImageLuminanceSource(image);
        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));

        Map<DecodeHintType, Object> hints = new HashMap<>();
        hints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);

        Result result = new MultiFormatReader().decode(bitmap, hints);
        String text = result.getText();

        System.out.println("✅ Scanned data: " +
                (text.length() > 100 ? text.substring(0, 100) + "..." : text));

        return text;
    }

    public void testScanning() {
        try {
            // First generate a test QR code
            QRCodeGenerator generator = new QRCodeGenerator();
            String testData = "Test QR Code Scanning - " + System.currentTimeMillis();
            generator.generateQRToFile(testData, "scan-test.png");

            // Now scan it
            System.out.println("\n" + "=".repeat(50));
            System.out.println("🔍 TESTING QR CODE SCANNING");
            System.out.println("=".repeat(50));

            String scanned = scanFromFile("scan-test.png");

            if (testData.equals(scanned)) {
                System.out.println("\n✅ SUCCESS: QR code scanned correctly!");
            } else {
                System.out.println("\n⚠️  WARNING: Scanned data doesn't match!");
            }

        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
}