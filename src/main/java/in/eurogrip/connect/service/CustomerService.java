package in.eurogrip.connect.service;

import in.eurogrip.connect.dto.CustomerSummary;
import in.eurogrip.connect.dto.TyreSaleResponse;
import in.eurogrip.connect.entity.TyreSale;
import in.eurogrip.connect.repository.TyreSaleRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** A shop's own riders, built from the details saved on its sales. */
@Service
public class CustomerService {

    /** A simple reminder rule, not a measure of tyre wear. */
    private static final int CHECK_DUE_MONTHS = 12;

    private final TyreSaleRepository sales;
    private final RlsContextService rlsContext;

    public CustomerService(TyreSaleRepository sales, RlsContextService rlsContext) {
        this.sales = sales;
        this.rlsContext = rlsContext;
    }

    /** Most recent buyers first. */
    @Transactional(readOnly = true)
    public List<CustomerSummary> customersForCurrentShop() {
        UUID ownerId = rlsContext.setCurrentUserContext("MECHANIC").userId();
        List<TyreSale> identified = sales.findIdentifiedCustomerSales(ownerId);

        // A sale with only a vehicle number belongs to whoever gave a mobile number for that vehicle.
        Map<String, String> phoneByVehicle = new HashMap<>();
        for (TyreSale sale : identified) {
            if (sale.getCustomerPhone() != null && sale.getVehicleNumber() != null) {
                phoneByVehicle.putIfAbsent(sale.getVehicleNumber(), sale.getCustomerPhone());
            }
        }
        Map<String, List<TyreSale>> byCustomer = new LinkedHashMap<>();
        for (TyreSale sale : identified) {
            String phone = sale.getCustomerPhone() != null
                    ? sale.getCustomerPhone()
                    : phoneByVehicle.get(sale.getVehicleNumber());
            String key = phone != null ? phone : sale.getVehicleNumber();
            byCustomer.computeIfAbsent(key, unused -> new ArrayList<>()).add(sale);
        }
        LocalDate dueOnOrBefore = LocalDate.now().minusMonths(CHECK_DUE_MONTHS);
        return byCustomer.values().stream().map(history -> summarise(history, dueOnOrBefore)).toList();
    }

    private static CustomerSummary summarise(List<TyreSale> history, LocalDate dueOnOrBefore) {
        LocalDate lastSoldAt = history.get(0).getSoldAt();
        return new CustomerSummary(
                history.stream().map(TyreSale::getCustomerName).filter(Objects::nonNull).findFirst().orElse(null),
                history.stream().map(TyreSale::getCustomerPhone).filter(Objects::nonNull).findFirst().orElse(null),
                history.stream().map(TyreSale::getVehicleNumber).filter(Objects::nonNull).distinct().toList(),
                (int) history.stream().map(TyreSale::getSoldAt).distinct().count(),
                history.stream().mapToInt(TyreSale::getQuantity).sum(),
                lastSoldAt,
                !lastSoldAt.isAfter(dueOnOrBefore),
                history.stream().map(TyreSaleResponse::from).toList());
    }
}
