package converter;

import java.io.IOException;
import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

public class MarketRates {
    private static final URI FEED = URI.create("https://www.live-rates.com/rates?rate_format=xml");
    private static final URI ECB = URI.create("https://www.ecb.europa.eu/stats/eurofxref/eurofxref-daily.xml");
    private static final DateTimeFormatter UTC = DateTimeFormatter
            .ofPattern("uuuu-MM-dd HH:mm 'UTC'").withZone(ZoneOffset.UTC);
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8)).build();
    private Map<String, Quote> quotes = Map.of();
    private String dailySource;
    private Instant refreshAfter = Instant.MIN;

    // All quotes in one download share a base: USD for Live-Rates or EUR for ECB.
    record Quote(BigDecimal rate, Instant time) {}

    public record Conversion(BigDecimal amount, String sourceLabel) {}

    public Conversion convert(BigDecimal input, Currency from, Currency to) throws Exception {
        if (from == to) {
            return new Conversion(input.setScale(2, RoundingMode.HALF_UP), "Same currency");
        }
        if (!Instant.now().isBefore(refreshAfter)) {
            refresh();
            refreshAfter = Instant.now().plus(Duration.ofMinutes(21));
        }
        Quote origin = quotes.get(from.name());
        Quote target = quotes.get(to.name());
        BigDecimal amount = input.multiply(target.rate()).divide(origin.rate(), 2, RoundingMode.HALF_UP);
        Instant oldest = origin.time().isBefore(target.time()) ? origin.time() : target.time();
        String label = dailySource == null ? "Live-Rates | " + UTC.format(oldest) : dailySource;
        return new Conversion(amount, label);
    }

    private void refresh() throws Exception {
        try {
            quotes = complete(parseQuotes(download(FEED)));
            dailySource = null;
        } catch (InterruptedException interrupted) {
            throw interrupted;
        } catch (Exception unavailable) {
            System.err.println("Trying ECB daily rates. Live-Rates: " + unavailable.getMessage());
            loadDailyRates();
        }
    }

    private static Map<String, Quote> complete(Map<String, Quote> rates) throws IOException {
        if (!rates.containsKey("INR")) throw new IOException("Missing INR rate");
        for (Currency currency : Currency.values()) {
            if (!rates.containsKey(currency.name())) throw new IOException("Missing " + currency.name());
        }
        return rates;
    }

    private void loadDailyRates() throws Exception {
        var rows = parseXml(download(ECB)).getElementsByTagName("Cube");
        Map<String, Quote> daily = new HashMap<>();
        LocalDate date = null;
        for (int i = 0; i < rows.getLength(); i++) {
            Element row = (Element) rows.item(i);
            if (row.hasAttribute("time")) date = LocalDate.parse(row.getAttribute("time"));
            if (row.hasAttribute("rate")) {
                var rate = new BigDecimal(row.getAttribute("rate"));
                if (rate.signum() > 0) daily.put(row.getAttribute("currency"), new Quote(rate, Instant.EPOCH));
            }
        }
        if (date == null) throw new IOException("Missing ECB publication date");
        daily.put("EUR", new Quote(BigDecimal.ONE, Instant.EPOCH));
        quotes = complete(daily);
        dailySource = "ECB daily reference | " + date;
    }

    private byte[] download(URI feed) throws Exception {
        var request = HttpRequest.newBuilder(feed).timeout(Duration.ofSeconds(10))
                .header("Accept", "application/xml, text/xml").GET().build();
        var response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());
        if (response.statusCode() != 200) {
            throw new IOException("Rate service returned HTTP " + response.statusCode());
        }
        return response.body();
    }

    private static Document parseXml(byte[] body) throws Exception {
        var factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        var parser = factory.newDocumentBuilder();
        parser.setErrorHandler(new DefaultHandler());
        try {
            // Let the XML parser read the encoding and any byte-order mark.
            return parser.parse(new ByteArrayInputStream(body));
        } catch (SAXException invalidXml) {
            throw new IOException("The service returned an unreadable XML response.", invalidXml);
        }
    }

    private static Map<String, Quote> parseQuotes(byte[] body) throws Exception {
        var rows = parseXml(body).getElementsByTagName("object");
        Map<String, Quote> quotes = new HashMap<>();
        for (int i = 0; i < rows.getLength(); i++) {
            readPair((Element) rows.item(i), quotes);
        }
        if (!quotes.containsKey("INR")) {
            throw new IOException("INR quote unavailable");
        }
        // One US dollar always buys one US dollar.
        quotes.put("USD", new Quote(BigDecimal.ONE, quotes.get("INR").time()));
        return quotes;
    }

    private static void readPair(Element row, Map<String, Quote> quotes) {
        String pair = field(row, "currency");
        if (!pair.matches("USD/[A-Z]{3}|[A-Z]{3}/USD")) return;
        try {
            BigDecimal rate = new BigDecimal(field(row, "rate"));
            if (rate.signum() <= 0) return;
            Instant time = Instant.ofEpochMilli(Long.parseLong(field(row, "timestamp")));
            if (time.toEpochMilli() <= 0) return;
            String[] codes = pair.split("/");
            String currency = codes[1];
            if (currency.equals("USD")) {
                currency = codes[0];
                rate = BigDecimal.ONE.divide(rate, MathContext.DECIMAL128);
            }
            quotes.put(currency, new Quote(rate, time));
        } catch (NumberFormatException ignored) {
            // Skip unavailable quotes so other currencies still work.
        }
    }

    private static String field(Element row, String name) {
        var node = row.getElementsByTagName(name).item(0);
        return node == null ? "" : node.getTextContent().trim();
    }
}
