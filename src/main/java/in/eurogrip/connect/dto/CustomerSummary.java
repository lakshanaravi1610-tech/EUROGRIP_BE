package in.eurogrip.connect.dto;

import java.time.LocalDate;
import java.util.List;

/** One rider of a shop. {@code visits} counts the different days they bought on. */
public record CustomerSummary(
        String name,
        String phone,
        List<String> vehicleNumbers,
        int visits,
        int tyres,
        LocalDate lastSoldAt,
        boolean checkDue,
        List<TyreSaleResponse> purchases) {
}
