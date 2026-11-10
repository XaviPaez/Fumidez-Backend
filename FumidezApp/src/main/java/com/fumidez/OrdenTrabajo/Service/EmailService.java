package com.fumidez.OrdenTrabajo.Service;

import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.util.Locale;

@Service("workOrderEmailService")
public class EmailService {

    @Value("${app.mail.from:${MAIL_USERNAME:}}")
    private String fromAddress;

    private final JavaMailSender mailSender;


    public EmailService(
            JavaMailSender mailSender
    ) {
        this.mailSender = mailSender;
    }


    // =========================================================
    // FORMATEAR FECHA
    // =========================================================

    private String formatearFecha(Date fecha) {

        if (fecha == null) {
            return "Fecha por confirmar";
        }

        /*
         * La fecha de la orden está almacenada como Date y puede
         * representar 00:00 UTC. Para una fecha de agenda NO
         * queremos convertirla a la zona horaria de Ecuador,
         * porque eso podría retroceder al día anterior.
         *
         * La interpretamos explícitamente en UTC para conservar
         * el día calendario almacenado.
         */

        java.time.LocalDate fechaLocal =
                fecha.toInstant()
                        .atZone(
                                java.time.ZoneOffset.UTC
                        )
                        .toLocalDate();


        java.time.format.DateTimeFormatter formato =
                java.time.format.DateTimeFormatter.ofPattern(
                        "EEEE, dd 'de' MMMM 'de' yyyy",
                        new Locale("es", "EC")
                );


        String resultado =
                fechaLocal.format(formato);


        return resultado.substring(0, 1)
                .toUpperCase(new Locale("es", "EC"))
                +
                resultado.substring(1);
    }
    // =========================================================
    // FORMATEAR HORA
    // =========================================================

    private String formatearHora(
            LocalTime hora
    ) {

        if (hora == null) {
            return "Hora por confirmar";
        }

        DateTimeFormatter formato =
                DateTimeFormatter.ofPattern(
                        "HH:mm"
                );

        return hora.format(formato);
    }


    // =========================================================
    // CORREO PARA TÉCNICO
    // =========================================================

    public void sendAssignedWorkEmail(
            String toEmail,
            String usuarioNombre,
            String clienteNombre,
            Date scheduledDate,
            LocalTime scheduledTime,
            LocalTime scheduledEndTime
    ) {
        sendAssignedWorkEmail(toEmail, usuarioNombre, clienteNombre, scheduledDate,
                scheduledTime, scheduledEndTime, false);
    }

    public void sendAssignedWorkEmail(
            String toEmail,
            String usuarioNombre,
            String clienteNombre,
            Date scheduledDate,
            LocalTime scheduledTime,
            LocalTime scheduledEndTime,
            boolean actualizacion
    ) {

        try {

            MimeMessage message =
                    mailSender.createMimeMessage();

            MimeMessageHelper helper =
                    new MimeMessageHelper(
                            message,
                            true,
                            "UTF-8"
                    );


            helper.setTo(toEmail);

            helper.setSubject(
                    actualizacion ? "Orden de Trabajo Actualizada - Fumidez"
                            : "Nueva Orden de Trabajo Asignada - Fumidez"
            );


            String fecha =
                    formatearFecha(
                            scheduledDate
                    );

            String horaInicio =
                    formatearHora(
                            scheduledTime
                    );

            String horaFin =
                    scheduledEndTime != null
                            ? formatearHora(
                            scheduledEndTime
                    )
                            : null;


            String horario =
                    horaFin != null
                            ? horaInicio + " - " + horaFin
                            : horaInicio;


            String htmlContent = """
                <html>

                <head>

                    <style>

                        body {
                            font-family: Arial, sans-serif;
                            background-color: #f4f4f4;
                            margin: 0;
                            padding: 0;
                        }

                        .container {
                            background-color: #ffffff;
                            padding: 25px;
                            margin: 30px auto;
                            border-radius: 10px;
                            box-shadow: 0 0 10px rgba(0, 0, 0, 0.1);
                            max-width: 600px;
                            border-top: 5px solid #d32f2f;
                        }

                        .title {
                            color: #0d47a1;
                            font-size: 22px;
                            margin-bottom: 20px;
                            font-weight: bold;
                        }

                        .content {
                            font-size: 16px;
                            color: #333333;
                            line-height: 1.6;
                        }

                        .work-info {
                            background-color: #f7f9fc;
                            border-left: 4px solid #0d47a1;
                            padding: 15px;
                            margin: 20px 0;
                            border-radius: 4px;
                        }

                        .work-info p {
                            margin: 6px 0;
                        }

                        .footer {
                            margin-top: 30px;
                            text-align: center;
                            font-size: 13px;
                            color: #888888;
                        }

                    </style>

                </head>


                <body>

                    <div class="container">

                        <div class="title">
                            Nueva Orden de Trabajo Asignada
                        </div>


                        <div class="content">

                            Estimado/a
                            <strong>%s</strong>,
                            <br><br>

                            Se le ha asignado una nueva orden de trabajo.

                            <div class="work-info">

                                <p>
                                    <strong>Cliente:</strong>
                                    %s
                                </p>

                                <p>
                                    <strong>Fecha del trabajo:</strong>
                                    %s
                                </p>

                                <p>
                                    <strong>Horario:</strong>
                                    %s
                                </p>

                            </div>

                            Por favor revise su cronograma
                            y asegúrese de estar disponible
                            en la fecha y horario indicados.

                            <br><br>

                            Saludos cordiales,
                            <br>

                            <strong>
                                Equipo de Fumidez
                            </strong>

                        </div>


                        <div class="footer">
                            Fumidez - Control de Plagas
                        </div>

                    </div>

                </body>

                </html>
                """.replace("Nueva Orden de Trabajo Asignada",
                        actualizacion ? "Orden de Trabajo Actualizada" : "Nueva Orden de Trabajo Asignada")
                    .replace("Se le ha asignado una nueva orden de trabajo.",
                        actualizacion ? "La orden de trabajo asignada ha sido actualizada. Revise los datos vigentes a continuación."
                                : "Se le ha asignado una nueva orden de trabajo.")
                    .formatted(
                    usuarioNombre,
                    clienteNombre,
                    fecha,
                    horario
            );


            helper.setText(
                    htmlContent,
                    true
            );


            helper.setFrom(
                    fromAddress,
                    "Fumidez Control de Plagas"
            );


            message.addHeader(
                    "X-Priority",
                    "1"
            );


            message.addHeader(
                    "X-Mailer",
                    "Spring Boot Mail Service"
            );


            mailSender.send(
                    message
            );


            System.out.println(
                    "Correo de orden enviado al técnico: "
                            + toEmail
            );


        } catch (Exception e) {

            System.err.println(
                    "No se pudo enviar correo al técnico "
                            + toEmail
                            + ": "
                            + e.getMessage()
            );

        }

    }


    // =========================================================
    // CORREO PARA CLIENTE / CONTACTO SUCURSAL
    // =========================================================

    public void sendWorkConfirmationToClient(
            String toEmail,
            String clientName,
            String serviceType,
            Date scheduledDate,
            LocalTime scheduledTime,
            LocalTime scheduledEndTime
    ) {
        sendWorkConfirmationToClient(toEmail, clientName, serviceType, scheduledDate,
                scheduledTime, scheduledEndTime, false);
    }

    public void sendWorkConfirmationToClient(
            String toEmail,
            String clientName,
            String serviceType,
            Date scheduledDate,
            LocalTime scheduledTime,
            LocalTime scheduledEndTime,
            boolean actualizacion
    ) {

        try {

            MimeMessage message =
                    mailSender.createMimeMessage();

            MimeMessageHelper helper =
                    new MimeMessageHelper(
                            message,
                            true,
                            "UTF-8"
                    );


            helper.setTo(
                    toEmail
            );


            helper.setSubject(
                    actualizacion ? "Actualización de Orden de Trabajo - Fumidez"
                            : "Confirmación de Servicio Programado - Fumidez"
            );


            String fecha =
                    formatearFecha(
                            scheduledDate
                    );


            String horaInicio =
                    formatearHora(
                            scheduledTime
                    );


            String horaFin =
                    scheduledEndTime != null
                            ? formatearHora(
                            scheduledEndTime
                    )
                            : null;


            String horario =
                    horaFin != null
                            ? horaInicio + " - " + horaFin
                            : horaInicio;


            String htmlContent = """
                <html>

                <head>

                    <style>

                        body {
                            font-family: Arial, sans-serif;
                            background-color: #f4f4f4;
                            margin: 0;
                            padding: 0;
                        }

                        .container {
                            background-color: #ffffff;
                            padding: 25px;
                            margin: 30px auto;
                            border-radius: 10px;
                            box-shadow: 0 0 10px rgba(0, 0, 0, 0.1);
                            max-width: 600px;
                            border-top: 5px solid #4CAF50;
                        }

                        .title {
                            color: #0d47a1;
                            font-size: 22px;
                            margin-bottom: 20px;
                            font-weight: bold;
                        }

                        .content {
                            font-size: 16px;
                            color: #333333;
                            line-height: 1.6;
                        }

                        .work-info {
                            background-color: #f7f9fc;
                            border-left: 4px solid #4CAF50;
                            padding: 15px;
                            margin: 20px 0;
                            border-radius: 4px;
                        }

                        .work-info p {
                            margin: 6px 0;
                        }

                        .footer {
                            margin-top: 30px;
                            text-align: center;
                            font-size: 13px;
                            color: #888888;
                        }

                    </style>

                </head>


                <body>

                    <div class="container">

                        <div class="title">
                            Servicio Programado
                        </div>


                        <div class="content">

                            Estimado/a
                            <strong>%s</strong>,
                            <br><br>

                            Le informamos que su servicio
                            ha sido programado correctamente.

                            <div class="work-info">

                                <p>
                                    <strong>Servicio:</strong>
                                    %s
                                </p>

                                <p>
                                    <strong>Fecha del trabajo:</strong>
                                    %s
                                </p>

                                <p>
                                    <strong>Horario:</strong>
                                    %s
                                </p>

                            </div>

                            Nuestro equipo estará en la ubicación
                            correspondiente durante el horario indicado.

                            <br><br>

                            Agradecemos su confianza en Fumidez.

                            <br><br>

                            Saludos cordiales,
                            <br>

                            <strong>
                                Equipo de Fumidez
                            </strong>

                        </div>


                        <div class="footer">
                            Fumidez - Control de Plagas
                        </div>

                    </div>

                </body>

                </html>
                """.replace("Servicio Programado",
                        actualizacion ? "Orden de Trabajo Actualizada" : "Servicio Programado")
                    .replace("ha sido programado correctamente.",
                        actualizacion ? "ha sido actualizado. A continuación encontrará los datos vigentes de la orden de trabajo."
                                : "ha sido programado correctamente.")
                    .formatted(
                    clientName,
                    serviceType,
                    fecha,
                    horario
            );


            helper.setText(
                    htmlContent,
                    true
            );


            helper.setFrom(
                    fromAddress,
                    "Fumidez Control de Plagas"
            );


            message.addHeader(
                    "X-Priority",
                    "1"
            );


            message.addHeader(
                    "X-Mailer",
                    "Spring Boot Mail Service"
            );


            mailSender.send(
                    message
            );


            System.out.println(
                    "Correo de confirmación enviado a: "
                            + toEmail
            );


        } catch (Exception e) {

            System.err.println(
                    "No se pudo enviar correo al cliente "
                            + toEmail
                            + ": "
                            + e.getMessage()
            );

        }

    }

}