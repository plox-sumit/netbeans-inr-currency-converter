package converter;

public enum Currency {
    USD("US dollar"), EUR("Euro"), GBP("British pound"), JPY("Japanese yen"),
    CNY("Chinese yuan"), CAD("Canadian dollar"), AUD("Australian dollar"),
    CHF("Swiss franc"), NZD("New Zealand dollar"), SGD("Singapore dollar");

    private final String label;

    Currency(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return name() + " - " + label;
    }
}
