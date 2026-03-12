package com.ss.auth_service.service;


import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailOtpSender {

    private final JavaMailSender mailSender;

    public EmailOtpSender(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendOtp(String toEmail, String otp) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setTo(toEmail);
            helper.setSubject("🔐 Your SS Constructions Login OTP");
            helper.setText(buildHtmlEmail(otp), true);
            
            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send OTP email", e);
        }
    }

    private String buildHtmlEmail(String otp) {
        String htmlTemplate = """
            <!DOCTYPE html>
            <html lang="en">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Login OTP - SS Constructions</title>
            </head>
            <body style="margin: 0; padding: 0; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f5f5f5;">
                <table role="presentation" style="width: 100%%; border-collapse: collapse; background-color: #f5f5f5; padding: 20px;">
                    <tr>
                        <td align="center" style="padding: 20px 0;">
                            <table role="presentation" style="width: 100%%; max-width: 600px; background-color: #ffffff; border-radius: 12px; box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1); overflow: hidden;">
                                <!-- Header -->
                                <tr>
                                    <td style="background: linear-gradient(135deg, #4682B4 0%%, #1E3A5F 100%%); padding: 30px 20px; text-align: center;">
                                        <h1 style="margin: 0; color: #ffffff; font-size: 28px; font-weight: 700; letter-spacing: 1px;">
                                            SS CONSTRUCTIONS
                                        </h1>
                                        <p style="margin: 8px 0 0 0; color: #E0F2FE; font-size: 14px; font-weight: 300;">
                                            Labour & Payroll Management System
                                        </p>
                                    </td>
                                </tr>
                                
                                <!-- Content -->
                                <tr>
                                    <td style="padding: 40px 30px;">
                                        <h2 style="margin: 0 0 20px 0; color: #1E3A5F; font-size: 22px; font-weight: 600;">
                                            🔐 Login Verification Code
                                        </h2>
                                        
                                        <p style="margin: 0 0 25px 0; color: #4A5568; font-size: 15px; line-height: 1.6;">
                                            Hello,
                                        </p>
                                        
                                        <p style="margin: 0 0 25px 0; color: #4A5568; font-size: 15px; line-height: 1.6;">
                                            You have requested a one-time password (OTP) to access your SS Constructions account. 
                                            Please use the verification code below to complete your login:
                                        </p>
                                        
                                        <!-- OTP Box -->
                                        <table role="presentation" style="width: 100%%; margin: 30px 0;">
                                            <tr>
                                                <td align="center" style="padding: 20px;">
                                                    <div style="background: linear-gradient(135deg, #4682B4 0%%, #1E3A5F 100%%); border-radius: 10px; padding: 25px; display: inline-block;">
                                                        <div style="font-size: 36px; font-weight: 700; color: #ffffff; letter-spacing: 8px; font-family: 'Courier New', monospace; text-align: center;">
                                                            %s
                                                        </div>
                                                    </div>
                                                </td>
                                            </tr>
                                        </table>
                                        
                                        <p style="margin: 25px 0 0 0; color: #718096; font-size: 13px; line-height: 1.6; text-align: center;">
                                            ⏰ This code is valid for <strong style="color: #E53E3E;">5 minutes</strong> only.
                                        </p>
                                        
                                        <p style="margin: 25px 0 0 0; color: #718096; font-size: 13px; line-height: 1.6;">
                                            <strong>Security Tips:</strong>
                                        </p>
                                        <ul style="margin: 10px 0 0 0; padding-left: 20px; color: #718096; font-size: 13px; line-height: 1.8;">
                                            <li>Never share your OTP with anyone</li>
                                            <li>SS Constructions will never ask for your OTP via phone or email</li>
                                            <li>If you didn't request this code, please ignore this email</li>
                                        </ul>
                                    </td>
                                </tr>
                                
                                <!-- Footer -->
                                <tr>
                                    <td style="background-color: #F7FAFC; padding: 25px 30px; text-align: center; border-top: 1px solid #E2E8F0;">
                                        <p style="margin: 0 0 10px 0; color: #718096; font-size: 12px; line-height: 1.6;">
                                            <strong style="color: #1E3A5F;">SS Constructions</strong><br>
                                            Cheveli Somaiah | Phone: 9849678296<br>
                                            Devender Nagar, Boduppal
                                        </p>
                                        <p style="margin: 15px 0 0 0; color: #A0AEC0; font-size: 11px; line-height: 1.6;">
                                            This is an automated email. Please do not reply to this message.
                                        </p>
                                    </td>
                                </tr>
                            </table>
                        </td>
                    </tr>
                </table>
            </body>
            </html>
            """;
        return String.format(htmlTemplate, otp);
    }
}
