package converter;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Predefined sample rates, expressed in INR per unit of foreign currency. */
public enum Currency {
    USD("83.00"), EUR("90.00"), GBP("105.00"), JPY("0.55");

    private final BigDecimal rate;

    Currency(String rate) {
        this.rate = new BigDecimal(rate);
    }

    public BigDecimal convert(BigDecimal rupees) {
        return rupees.divide(rate, 2, RoundingMode.HALF_UP);
    }
}

