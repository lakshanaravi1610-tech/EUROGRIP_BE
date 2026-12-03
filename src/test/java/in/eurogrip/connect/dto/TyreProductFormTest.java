package in.eurogrip.connect.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.math.BigDecimal;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class TyreProductFormTest {

    @Test
    void normalizesSkuAndRejectsInvalidPriceOrStock() {
        TyreProductForm form = new TyreProductForm();
        form.setSku("  tyre-001 ");
        form.setModel("City Ride");
        form.setTyreSize("90/90-12");
        form.setPrice(BigDecimal.ZERO);
        form.setStockQuantity(-1);

        assertEquals("TYRE-001", form.getSku());
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        try {
            Validator validator = factory.getValidator();
            Set<String> invalidFields = validator.validate(form).stream()
                    .map(error -> error.getPropertyPath().toString())
                    .collect(Collectors.toSet());

            assertTrue(invalidFields.contains("price"));
            assertTrue(invalidFields.contains("stockQuantity"));
        } finally {
            factory.close();
        }
    }
}
