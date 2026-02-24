package com.skTravels.servicesImpl;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.skTravels.entity.Booking;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final TicketPdfService pdfService;

    public void sendTicket(Booking booking) throws Exception {

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper =
                new MimeMessageHelper(message, true);

        helper.setTo(booking.getUser().getEmail());
        helper.setSubject("Your SK Travels Ticket");

        helper.setText("Your booking is confirmed.");

        byte[] pdf = pdfService.generateTicket(booking);

        helper.addAttachment("ticket.pdf",
                new ByteArrayResource(pdf));

        mailSender.send(message);
    }
}