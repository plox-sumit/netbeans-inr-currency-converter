# INR currency converter

## How it works

1. **Frontend** — [CurrencyConverter.java](src/converter/CurrencyConverter.java) builds the Swing window. Enter an amount in Indian rupees, choose a destination and click **Convert**. Zero and decimals such as `.50` are valid. Blank, negative or nonnumeric input displays an error.
2. **Backend** — [MarketRates.java](src/converter/MarketRates.java) downloads quotes from Live-Rates. It expresses each price as units per US dollar, then calculates **INR amount × target units per USD ÷ INR per USD**. It rounds the final answer to two decimal places.
3. **Result** — The frontend fetches the answer on a background thread so the window stays responsive. It shows the amount, currency code and UTC quote time. When two quotes are used, it shows the earlier time. If the feed is unreachable, it displays an error.

[Currency.java](src/converter/Currency.java) supplies the ten dropdown choices, with the country or region first. Rates are reused for 21 minutes. The first conversion after that interval requests a new download. A closed market can still return the last published quote.

## Open in NetBeans

Extract the ZIP, choose **File > Open Project**, select the **CurrencyConverter** folder and click **Run Project**. Use the default NetBeans JDK and an internet connection. The project uses only Java standard libraries.

## Submission files

- [Complete Java source](src/converter/) and NetBeans project files
- [Project report](Project%20Report.pdf) with conversion examples and test results
- [Nine application screenshots](screenshots/) covering valid amounts, rejected inputs, recovery and a network failure
- [Private GitHub repository](https://github.com/plox-sumit/netbeans-inr-currency-converter)
