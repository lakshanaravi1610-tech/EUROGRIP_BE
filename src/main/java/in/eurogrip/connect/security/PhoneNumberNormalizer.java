package in.eurogrip.connect.security;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class PhoneNumberNormalizer {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^(?:\\+91)?([6-9]\\d{9})$");

    private PhoneNumberNormalizer() {
    }

    public static String normalizeIndianMobile(String input) {
        if (input == null) {
            throw new IllegalArgumentException("Enter a valid Indian mobile number.");
        }
        String compact = input.replaceAll("[\\s()-]", "");
        Matcher matcher = PHONE_PATTERN.matcher(compact);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Enter a valid Indian mobile number with 10 digits.");
        }
        return "+91" + matcher.group(1);
    }
}
