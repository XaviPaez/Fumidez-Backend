package com.fumidez.Email.service;

import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service("passwordEmailService")
public class EmailService {

    @Value("${app.mail.from:${MAIL_USERNAME:}}")
    private String fromAddress;

    //@Autowired
    //private JavaMailSender emailSender;
    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }
    public void sendPasswordResetEmail(String toEmail, String resetLink) {
        try{
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(toEmail);
            helper.setSubject("Recuperación de Contraseña");

            String htmlContent = """
                <!DOCTYPE html>
                <html lang="es">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>Recuperación de Contraseña</title>
                    <style>
                        body {
                            font-family: 'Arial', sans-serif;
                            background-color: #f4f4f4;
                            margin: 0;
                            padding: 0;
                        }
                        .container {
                            background-color: #ffffff;
                            padding: 20px;
                            margin: 30px auto;
                            border-radius: 10px;
                            box-shadow: 0 0 10px rgba(0, 0, 0, 0.1);
                            max-width: 600px;
                            border-top: 5px solid #d32f2f;
                        }
                        .header {
                            text-align: center;
                            margin-bottom: 30px;
                        }
                        .title {
                            color: #0d47a1;
                            font-size: 22px;
                            margin-bottom: 20px;
                            text-align: center;
                        }
                        .content {
                            font-size: 16px;
                            color: #333;
                            line-height: 1.6;
                            text-align: center;
                        }
                        .button {
                            display: inline-block;
                            padding: 12px 24px;
                            margin: 20px 0;
                            background-color: #007bff;
                            color: #ffffff;
                            text-decoration: none;
                            border-radius: 5px;
                            font-size: 16px;
                        }
                        .footer {
                            margin-top: 30px;
                            text-align: center;
                            font-size: 14px;
                            color: #888;
                        }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="header">
                        </div>
                        <div class="title">Recuperación de Contraseña</div>
                        <div class="content">
                            <p>Hemos recibido una solicitud para restablecer la contraseña de tu cuenta. Haz clic en el botón de abajo para cambiar tu contraseña.</p>
                            <a href="%s" class="button">Cambiar Contraseña</a>
                            <p>Si no solicitaste un cambio de contraseña, puedes ignorar este correo electrónico.</p>
                        </div>
                        <div class="footer">
                            <p>&copy; 2025 Fumidez. Todos los derechos reservados.</p>
                        </div>
                    </div>
                </body>
                </html>
                """.formatted(resetLink);

            helper.setText(htmlContent, true);
            helper.setFrom(fromAddress, "Fumidez Control de Plagas");
            message.addHeader("X-Priority", "1"); // Alta prioridad
            message.addHeader("X-Mailer", "Spring Boot Mail Service");
            mailSender.send(message);
        }catch (Exception e){
            e.printStackTrace();
        }
    }
}
