package com.skTravels.servicesImpl;


import org.apache.tomcat.util.http.fileupload.ByteArrayOutputStream;
import org.springframework.stereotype.Service;

import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import com.skTravels.entity.Booking;

import com.skTravels.entity.BookingSeat;

@Service
public class TicketPdfService {

    public byte[] generateTicket(Booking booking) throws Exception {

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document();

        PdfWriter.getInstance(document, out);
        document.open();

        document.add(new Paragraph("SK TRAVELS BUS TICKET"));
        document.add(new Paragraph("PNR: " + booking.getPnrNumber()));
        document.add(new Paragraph("Status: CONFIRMED"));

        document.add(new Paragraph(
                booking.getTrip().getRoute().getSource()
                        + " → " +
                booking.getTrip().getRoute().getDestination()
        ));

        document.add(new Paragraph("Date: "
                + booking.getTrip().getJourneyDate()));

        document.add(new Paragraph("Passenger: "
                + booking.getUser().getUsername()));

        for (BookingSeat seat : booking.getBookingSeats()) {
            document.add(new Paragraph(
                    "Seat: " + seat.getTripSeat().getSeatNumber()
            ));
        }

        document.close();
        return out.toByteArray();
    }
}