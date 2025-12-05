package org.example;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Success Page Generator
 * Used by BOTH QR Code and Face ID authentication
 */
public class SuccessPage {

    public static String createHTML(String username, String email, String authMethod) {
        String timestamp = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        );

        return String.format("""
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login Successful</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        
        body {
            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
            background: linear-gradient(135deg, #4CAF50 0%%, #45a049 100%%);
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
            width: 100%%;
            box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
            text-align: center;
            animation: slideIn 0.5s ease-out;
        }
        
        @keyframes slideIn {
            from { opacity: 0; transform: translateY(-30px); }
            to { opacity: 1; transform: translateY(0); }
        }
        
        .success-icon {
            font-size: 100px;
            margin-bottom: 30px;
            animation: bounce 1s ease;
        }
        
        @keyframes bounce {
            0%%, 100%% { transform: scale(1); }
            50%% { transform: scale(1.1); }
        }
        
        h1 {
            color: #4CAF50;
            font-size: 36px;
            margin-bottom: 15px;
        }
        
        .user-info {
            background: #f8f9fa;
            border-radius: 15px;
            padding: 30px;
            margin: 30px 0;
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
        
        .auth-method {
            display: inline-block;
            padding: 8px 16px;
            background: #e3f2fd;
            color: #1976d2;
            border-radius: 20px;
            font-size: 14px;
            margin: 10px 0;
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
        <h1>Authentication Successful!</h1>
        <p>You have been authenticated via %s</p>
        
        <div class="user-info">
            <div class="user-name">%s</div>
            <div class="user-email">%s</div>
            <div class="auth-method">%s Authentication</div>
        </div>
        
        <div class="info-grid">
            <div class="info-card">
                <div class="info-label">Method</div>
                <div class="info-value">%s</div>
            </div>
            <div class="info-card">
                <div class="info-label">Status</div>
                <div class="info-value">🟢 Active</div>
            </div>
            <div class="info-card">
                <div class="info-label">Login Time</div>
                <div class="info-value">%s</div>
            </div>
        </div>
        
        <div class="features">
            <h2 style="color: #333; margin-bottom: 20px;">Passwordless Security Benefits</h2>
            
            <div class="feature-item">
                <div class="feature-icon">🔒</div>
                <div class="feature-text">
                    <h3>Enhanced Security</h3>
                    <p>No passwords to remember or steal</p>
                </div>
            </div>
            
            <div class="feature-item">
                <div class="feature-icon">⚡</div>
                <div class="feature-text">
                    <h3>Instant Access</h3>
                    <p>Login in seconds with biometrics or QR</p>
                </div>
            </div>
            
            <div class="feature-item">
                <div class="feature-icon">🛡️</div>
                <div class="feature-text">
                    <h3>Secure & Convenient</h3>
                    <p>Best of both worlds: security and ease</p>
                </div>
            </div>
        </div>
        
        <div class="action-buttons">
            <button class="button button-primary" onclick="alert('Dashboard coming soon!')">
                Go to Dashboard
            </button>
            <button class="button button-secondary" onclick="window.close()">
                Close Page
            </button>
        </div>
        
        <div class="timestamp">
            Authenticated at: %s
        </div>
    </div>
    
    <script>
        // Optional: Auto-close after 30 seconds
        // setTimeout(() => window.close(), 30000);
    </script>
</body>
</html>
""", authMethod, username, email, authMethod, authMethod, timestamp, timestamp);
    }
}