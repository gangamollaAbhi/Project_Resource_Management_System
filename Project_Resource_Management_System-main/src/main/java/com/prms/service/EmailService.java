package com.prms.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendEmployeeCredentials(
            String email,
            String employeeName,
            String password) {

        SimpleMailMessage message =
                new SimpleMailMessage();

        message.setTo(email);

        message.setSubject(
                "PRMS Employee Account Created");

        message.setText(

                "Welcome " + employeeName +

                "\n\nYour PRMS Employee Account has been created."

                + "\n\nUsername : " + email

                + "\nPassword : " + password

                + "\n\nLogin URL : http://localhost:9090/auth/login"

                + "\n\nPlease change your password after login."

        );

        mailSender.send(message);
    }
}