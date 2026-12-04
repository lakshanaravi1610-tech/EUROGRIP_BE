package in.eurogrip.connect.service;

import in.eurogrip.connect.security.PhoneNumberNormalizer;
import java.util.Locale;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** The optional rider details on a sale, tidied so the same rider is recognised next time. */
record SaleCustomer(String name, String phone, String vehicle) {

    private static final int NAME_LIMIT = 80;
    private static final Pattern VEHICLE = Pattern.compile("[A-Z0-9]{4,12}");

    static SaleCustomer of(String name, String phone, String vehicle) {
        return new SaleCustomer(tidyName(name), tidyPhone(phone), tidyVehicle(vehicle));
    }

    private static String tidyName(String input) {
        if (input == null || input.isBlank()) {
            return null;
        }
        String name = input.strip().replaceAll("\\s+", " ");
        if (name.length() > NAME_LIMIT) {
            throw invalid("sales.customerNameInvalid");
        }
        return name;
    }

    private static String tidyPhone(String input) {
        if (input == null || input.isBlank()) {
            return null;
        }
        try {
            return PhoneNumberNormalizer.normalizeIndianMobile(input.strip());
        } catch (IllegalArgumentException exception) {
            throw invalid("sales.customerPhoneInvalid");
        }
    }

    private static String tidyVehicle(String input) {
        if (input == null || input.isBlank()) {
            return null;
        }
        String vehicle = input.replaceAll("[\\s-]", "").toUpperCase(Locale.ROOT);
        if (!VEHICLE.matcher(vehicle).matches()) {
            throw invalid("sales.vehicleInvalid");
        }
        return vehicle;
    }

    /* The reason is a key in the frontend message files. */
    private static ResponseStatusException invalid(String messageKey) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, messageKey);
    }
}
