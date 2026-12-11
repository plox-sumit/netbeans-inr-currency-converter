package converter;

import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.*;
import java.time.*;
import java.util.HashMap;
import java.util.Map;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;

public class MarketRates {
    private static final URI FEED = URI.create("https://www.live-rates.com/rates?rate_format=xml");
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8)).build();
    private Map<String, Quote> perDollar = Map.of();
    private Instant refreshAfter = Instant.MIN;

    // Each feed quote is normalized to units of currency per US dollar.
    record Quote(BigDecimal rate, Instant time) {}

    public record Conversion(BigDecimal amount, Instant quotedAt) {}

    public Conversion convert(BigDecimal rupees, Currency currency) throws Exception {
        if (!Instant.now().isBefore(refreshAfter)) {
            perDollar = download();
            refreshAfter = Instant.now().plus(Duration.ofMinutes(21));
        }
        Quote inr = perDollar.get("INR");
        Quote target = perDollar.get(currency.name());
        if (target == null) {
            throw new IOException("Missing currency quote");
        }
        // INR amount x target units per USD / INR per USD.
        BigDecimal amount = rupees.multiply(target.rate()).divide(inr.rate(), 2, RoundingMode.HALF_UP);
        Instant oldest = inr.time().isBefore(target.time()) ? inr.time() : target.time();
        return new Conversion(amount, oldest);
    }

    private Map<String, Quote> download() throws Exception {
        var request = HttpRequest.newBuilder(FEED).timeout(Duration.ofSeconds(15)).GET().build();
        var response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Rate service returned HTTP " + response.statusCode());
        }
        return parseQuotes(response.body());
    }

    private static Map<String, Quote> parseQuotes(String xmlText) throws Exception {
        var factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        var xml = factory.newDocumentBuilder().parse(new InputSource(new StringReader(xmlText)));
        var rows = xml.getElementsByTagName("object");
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
