package converter;

public enum Currency {
    INR("India - Indian rupee"),
    USD("United States - US dollar"),
    EUR("Euro area - Euro"),
    GBP("United Kingdom - British pound"),
    JPY("Japan - Japanese yen"),
    CNY("China - Chinese yuan"),
    CAD("Canada - Canadian dollar"),
    AUD("Australia - Australian dollar"),
    CHF("Switzerland - Swiss franc"),
    NZD("New Zealand - New Zealand dollar"),
    SGD("Singapore - Singapore dollar");

    private final String label;

    Currency(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label + " (" + name() + ")";
    }
}
