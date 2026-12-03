package in.eurogrip.connect.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class PhoneNumberNormalizerTest {

    @Test
    void normalizesTenDigitNumberToIndiaE164() {
        assertEquals("+919876543210", PhoneNumberNormalizer.normalizeIndianMobile("98765 43210"));
    }

    @Test
    void acceptsNumberAlreadyInIndiaE164Format() {
        assertEquals("+919876543210", PhoneNumberNormalizer.normalizeIndianMobile("+91 9876543210"));
    }

    @Test
    void rejectsNumbersOutsideIndianMobileRange() {
        assertThrows(IllegalArgumentException.class,
                () -> PhoneNumberNormalizer.normalizeIndianMobile("1234567890"));
    }
}
