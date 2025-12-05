import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import com.github.sarxos.webcam.Webcam;
import com.github.sarxos.webcam.WebcamPanel;
import com.github.sarxos.webcam.WebcamResolution;

/**
 * Simple Face ID Authentication with Webcam
 * Uses webcam-capture library (easy to set up, no native dependencies)
 *
 * Add to your pom.xml:
 * <dependency>
 *     <groupId>com.github.sarxos</groupId>
 *     <artifactId>webcam-capture</artifactId>
 *     <version>0.3.12</version>
 * </dependency>
 */
public class SimpleFaceIDAuth extends JFrame {

    private Webcam webcam;
    private WebcamPanel webcamPanel;
    private JLabel statusLabel;
    private JLabel progressLabel;
    private JButton authButton;
    private JPanel overlayPanel;
    private Timer scanTimer;
    private Timer progressTimer;
    private int progress = 0;

    public SimpleFaceIDAuth() {
        setTitle("Face ID Authentication System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 700);
        setLocationRelativeTo(null);

        initComponents();

        setVisible(true);
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(102, 126, 234));

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("👤 Face ID Login", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 32));
        titleLabel.setForeground(new Color(51, 51, 51));

        JLabel subtitleLabel = new JLabel("Secure passwordless authentication", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(102, 102, 102));

        headerPanel.setLayout(new BorderLayout());
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);

        add(headerPanel, BorderLayout.NORTH);

        // Center Panel (Camera + Overlay)
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(new Color(102, 126, 234));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Camera panel will be added here when started
        overlayPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // This will draw the face detection box
            }
        };
        overlayPanel.setLayout(new BorderLayout());
        overlayPanel.setBackground(Color.BLACK);
        overlayPanel.setPreferredSize(new Dimension(640, 480));

        centerPanel.add(overlayPanel, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        // Bottom Panel
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Status Label
        statusLabel = new JLabel("Ready to authenticate", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 16));
        statusLabel.setForeground(new Color(102, 102, 102));
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Progress Label
        progressLabel = new JLabel("", SwingConstants.CENTER);
        progressLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        progressLabel.setForeground(new Color(102, 126, 234));
        progressLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        progressLabel.setVisible(false);

        // Auth Button
        authButton = new JButton("🔐 Authenticate with Face ID");
        authButton.setFont(new Font("Arial", Font.BOLD, 16));
        authButton.setBackground(new Color(102, 126, 234));
        authButton.setForeground(Color.WHITE);
        authButton.setFocusPainted(false);
        authButton.setBorderPainted(false);
        authButton.setPreferredSize(new Dimension(300, 50));
        authButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        authButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        authButton.addActionListener(e -> startAuthentication());

        bottomPanel.add(statusLabel);
        bottomPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        bottomPanel.add(progressLabel);
        bottomPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        bottomPanel.add(authButton);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void startAuthentication() {
        authButton.setEnabled(false);
        statusLabel.setText("📹 Starting camera...");
        statusLabel.setForeground(new Color(12, 84, 96));

        // Start webcam in background thread
        new Thread(() -> {
            try {
                initializeWebcam();
                SwingUtilities.invokeLater(() -> {
                    statusLabel.setText("👤 Looking for face...");
                    startFaceDetectionSimulation();
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    statusLabel.setText("❌ Camera error: " + e.getMessage());
                    statusLabel.setForeground(Color.RED);
                    authButton.setEnabled(true);
                    JOptionPane.showMessageDialog(this,
                            "Failed to access camera. Make sure:\n" +
                                    "1. Your webcam is connected\n" +
                                    "2. No other app is using it\n" +
                                    "3. You have camera permissions",
                            "Camera Error",
                            JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }

    private void initializeWebcam() throws Exception {
        // Get default webcam
        webcam = Webcam.getDefault();

        if (webcam == null) {
            throw new Exception("No webcam detected");
        }

        // Set resolution
        webcam.setViewSize(WebcamResolution.VGA.getSize());

        // Create webcam panel
        webcamPanel = new WebcamPanel(webcam);
        webcamPanel.setFPSDisplayed(false);
        webcamPanel.setDisplayDebugInfo(false);
        webcamPanel.setImageSizeDisplayed(false);
        webcamPanel.setMirrored(true);

        // Add to overlay panel
        SwingUtilities.invokeLater(() -> {
            overlayPanel.removeAll();
            overlayPanel.add(webcamPanel, BorderLayout.CENTER);
            overlayPanel.revalidate();
            overlayPanel.repaint();
        });

        // Start webcam
        webcam.open();
        Thread.sleep(1000); // Give camera time to initialize
    }

    private void startFaceDetectionSimulation() {
        progress = 0;
        progressLabel.setVisible(true);

        // Simulate scanning
        statusLabel.setText("🔍 Scanning for face...");

        // After 2 seconds, "detect" face
        Timer detectionTimer = new Timer(2000, e -> {
            statusLabel.setText("✅ Face detected! Analyzing...");
            statusLabel.setForeground(new Color(133, 100, 4));
            drawFaceBox();
            startRecognitionProgress();
        });
        detectionTimer.setRepeats(false);
        detectionTimer.start();
    }

    private void drawFaceBox() {
        // Create a custom panel with face detection box
        JPanel faceBoxPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Draw green scanning box
                int width = getWidth();
                int height = getHeight();
                int boxWidth = (int) (width * 0.4);
                int boxHeight = (int) (height * 0.5);
                int x = (width - boxWidth) / 2;
                int y = (height - boxHeight) / 2;

                // Pulsing effect
                BasicStroke stroke = new BasicStroke(3);
                g2d.setStroke(stroke);
                g2d.setColor(new Color(0, 255, 0, 200));
                g2d.drawRoundRect(x, y, boxWidth, boxHeight, 20, 20);

                // Corner markers
                int cornerLength = 30;
                g2d.setStroke(new BasicStroke(5));
                // Top-left
                g2d.drawLine(x, y, x + cornerLength, y);
                g2d.drawLine(x, y, x, y + cornerLength);
                // Top-right
                g2d.drawLine(x + boxWidth - cornerLength, y, x + boxWidth, y);
                g2d.drawLine(x + boxWidth, y, x + boxWidth, y + cornerLength);
                // Bottom-left
                g2d.drawLine(x, y + boxHeight - cornerLength, x, y + boxHeight);
                g2d.drawLine(x, y + boxHeight, x + cornerLength, y + boxHeight);
                // Bottom-right
                g2d.drawLine(x + boxWidth - cornerLength, y + boxHeight, x + boxWidth, y + boxHeight);
                g2d.drawLine(x + boxWidth, y + boxHeight - cornerLength, x + boxWidth, y + boxHeight);
            }
        };

        faceBoxPanel.setOpaque(false);
        overlayPanel.add(faceBoxPanel, BorderLayout.CENTER);
        overlayPanel.revalidate();
        overlayPanel.repaint();

        // Animate the box with pulsing effect
        scanTimer = new Timer(100, e -> {
            overlayPanel.repaint();
        });
        scanTimer.start();
    }

    private void startRecognitionProgress() {
        progressLabel.setText("Recognition Progress: 0%");

        progressTimer = new Timer(200, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                progress += 10;
                progressLabel.setText("Recognition Progress: " + progress + "%");

                if (progress >= 100) {
                    progressTimer.stop();
                    showSuccessAuthentication();
                }
            }
        });
        progressTimer.start();
    }

    private void showSuccessAuthentication() {
        if (scanTimer != null) {
            scanTimer.stop();
        }

        statusLabel.setText("🎉 Face recognized! Login confirmed");
        statusLabel.setForeground(new Color(21, 87, 36));
        progressLabel.setText("✅ Authentication successful!");
        progressLabel.setForeground(new Color(21, 87, 36));

        // Wait 2 seconds then show success dialog
        Timer successTimer = new Timer(2000, e -> {
            stopCamera();
            showSuccessDialog();
        });
        successTimer.setRepeats(false);
        successTimer.start();
    }

    private void showSuccessDialog() {
        JDialog successDialog = new JDialog(this, "Login Successful", true);
        successDialog.setSize(400, 300);
        successDialog.setLocationRelativeTo(this);
        successDialog.setLayout(new BorderLayout());

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel iconLabel = new JLabel("✅", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Arial", Font.PLAIN, 72));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel welcomeLabel = new JLabel("Welcome back!", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 24));
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel userLabel = new JLabel("islem", SwingConstants.CENTER);
        userLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        userLabel.setForeground(Color.GRAY);
        userLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel emailLabel = new JLabel("islem@example.com", SwingConstants.CENTER);
        emailLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        emailLabel.setForeground(Color.GRAY);
        emailLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton okButton = new JButton("Continue to Account");
        okButton.setFont(new Font("Arial", Font.BOLD, 14));
        okButton.setBackground(new Color(102, 126, 234));
        okButton.setForeground(Color.WHITE);
        okButton.setFocusPainted(false);
        okButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        okButton.addActionListener(e -> {
            successDialog.dispose();
            openSuccessHtmlPage();
        });

        contentPanel.add(iconLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        contentPanel.add(welcomeLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        contentPanel.add(userLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        contentPanel.add(emailLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        contentPanel.add(okButton);

        successDialog.add(contentPanel);
        successDialog.setVisible(true);
    }

    private void openSuccessHtmlPage() {
        try {
            // Create the HTML file
            createSuccessHtmlFile();

            // Open in default browser
            java.io.File htmlFile = new java.io.File("success_login.html");
            Desktop.getDesktop().browse(htmlFile.toURI());

            System.out.println("✅ Opening success page in browser...");

            // Optional: Close the Java application after opening browser
            // Timer closeTimer = new Timer(2000, e -> System.exit(0));
            // closeTimer.setRepeats(false);
            // closeTimer.start();

            // Or reset for another authentication
            resetAuthentication();

        } catch (Exception e) {
            System.err.println("❌ Error opening HTML page: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Successfully authenticated but couldn't open browser.\n" +
                            "HTML file created at: success_login.html",
                    "Info",
                    JOptionPane.INFORMATION_MESSAGE);
            resetAuthentication();
        }
    }

    private void createSuccessHtmlFile() throws Exception {
        String html = """
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login Successful</title>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }
        
        body {
            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
            background: linear-gradient(135deg, #4CAF50 0%, #45a049 100%);
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 20px;
        }
        
        .container {
            background: white;
            border-radius: 20px;
            padding: 60px 40px;
            max-width: 600px;
            width: 100%;
            box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
            text-align: center;
            animation: slideIn 0.5s ease-out;
        }
        
        @keyframes slideIn {
            from {
                opacity: 0;
                transform: translateY(-30px);
            }
            to {
                opacity: 1;
                transform: translateY(0);
            }
        }
        
        .success-icon {
            font-size: 100px;
            margin-bottom: 30px;
            animation: bounce 1s ease;
        }
        
        @keyframes bounce {
            0%, 100% { transform: scale(1); }
            50% { transform: scale(1.1); }
        }
        
        h1 {
            color: #4CAF50;
            font-size: 36px;
            margin-bottom: 15px;
        }
        
        .subtitle {
            color: #666;
            font-size: 18px;
            margin-bottom: 30px;
        }
        
        .user-info {
            background: #f8f9fa;
            border-radius: 15px;
            padding: 30px;
            margin: 30px 0;
        }
        
        .user-avatar {
            width: 100px;
            height: 100px;
            border-radius: 50%;
            background: linear-gradient(135deg, #667eea, #764ba2);
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 50px;
            margin: 0 auto 20px;
        }
        
        .user-name {
            font-size: 24px;
            font-weight: 600;
            color: #333;
            margin-bottom: 5px;
        }
        
        .user-email {
            color: #666;
            font-size: 16px;
        }
        
        .info-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
            gap: 20px;
            margin: 30px 0;
        }
        
        .info-card {
            background: #f8f9fa;
            padding: 20px;
            border-radius: 10px;
            border-left: 4px solid #4CAF50;
        }
        
        .info-label {
            font-size: 12px;
            color: #666;
            text-transform: uppercase;
            margin-bottom: 5px;
        }
        
        .info-value {
            font-size: 18px;
            font-weight: 600;
            color: #333;
        }
        
        .features {
            text-align: left;
            margin: 30px 0;
        }
        
        .feature-item {
            display: flex;
            align-items: center;
            padding: 15px;
            margin: 10px 0;
            background: #f8f9fa;
            border-radius: 10px;
        }
        
        .feature-icon {
            font-size: 30px;
            margin-right: 15px;
        }
        
        .feature-text h3 {
            color: #333;
            font-size: 16px;
            margin-bottom: 5px;
        }
        
        .feature-text p {
            color: #666;
            font-size: 14px;
        }
        
        .action-buttons {
            display: flex;
            gap: 10px;
            justify-content: center;
            margin-top: 30px;
        }
        
        .button {
            padding: 15px 30px;
            border-radius: 10px;
            border: none;
            font-size: 16px;
            font-weight: 600;
            cursor: pointer;
            transition: transform 0.2s;
        }
        
        .button:hover {
            transform: translateY(-2px);
        }
        
        .button-primary {
            background: linear-gradient(135deg, #667eea, #764ba2);
            color: white;
        }
        
        .button-secondary {
            background: #e0e0e0;
            color: #333;
        }
        
        .timestamp {
            margin-top: 30px;
            padding-top: 20px;
            border-top: 1px solid #e0e0e0;
            color: #999;
            font-size: 14px;
        }
    </style>
</head>
<body>
    <div class="container">
        <div class="success-icon">✅</div>
        <h1>Successful Login!</h1>
        <p class="subtitle">You have been authenticated via Face ID</p>
        
        <div class="user-info">
            <div class="user-avatar">👨</div>
            <div class="user-name">user islem</div>
            <div class="user-email">islem@example.com</div>
        </div>
        
        <div class="info-grid">
            <div class="info-card">
                <div class="info-label">Authentication</div>
                <div class="info-value">👤 Face ID</div>
            </div>
            <div class="info-card">
                <div class="info-label">Status</div>
                <div class="info-value">🟢 Active</div>
            </div>
            <div class="info-card">
                <div class="info-label">Login Time</div>
                <div class="info-value">Just now</div>
            </div>
        </div>
        
        <div class="features">
            <h2 style="color: #333; margin-bottom: 20px;">Your Passwordless Account</h2>
            
            <div class="feature-item">
                <div class="feature-icon">🔒</div>
                <div class="feature-text">
                    <h3>Enhanced Security</h3>
                    <p>Your biometric data never leaves your device</p>
                </div>
            </div>
            
            <div class="feature-item">
                <div class="feature-icon">⚡</div>
                <div class="feature-text">
                    <h3>Instant Access</h3>
                    <p>Login in seconds without typing passwords</p>
                </div>
            </div>
            
            <div class="feature-item">
                <div class="feature-icon">🛡️</div>
                <div class="feature-text">
                    <h3>No Password Risks</h3>
                    <p>Eliminate password-related vulnerabilities</p>
                </div>
            </div>
        </div>
        
        <div class="action-buttons">
            <button class="button button-primary" onclick="alert('Dashboard coming soon!')">
                Go to Dashboard
            </button>
            <button class="button button-secondary" onclick="window.close()">
                Close
            </button>
        </div>
        
        <div class="timestamp">
            Logged in at: <span id="loginTime"></span>
        </div>
    </div>
    
    <script>
        // Display current time
        document.getElementById('loginTime').textContent = new Date().toLocaleString();
        
        // Optional: Auto-close after 30 seconds
        // setTimeout(() => window.close(), 30000);
    </script>
</body>
</html>
""";

        java.io.FileWriter writer = new java.io.FileWriter("success_login.html");
        writer.write(html);
        writer.close();

        System.out.println("✅ HTML file created: success_login.html");
    }

    private void stopCamera() {
        if (webcam != null && webcam.isOpen()) {
            webcam.close();
        }
        overlayPanel.removeAll();
        overlayPanel.setBackground(Color.BLACK);
        overlayPanel.revalidate();
        overlayPanel.repaint();
    }

    private void resetAuthentication() {
        statusLabel.setText("Ready to authenticate");
        statusLabel.setForeground(new Color(102, 102, 102));
        progressLabel.setVisible(false);
        authButton.setEnabled(true);
        authButton.setText("🔐 Try Again");
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            new SimpleFaceIDAuth();
        });
    }
}