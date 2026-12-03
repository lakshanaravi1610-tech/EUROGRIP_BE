package in.eurogrip.connect.dto;

import java.math.BigDecimal;

public record SalesByRegion(String region, long tyreUnits, BigDecimal profit) {
}
