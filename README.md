# Currency converter

## How it works

1. **Frontend** — [CurrencyConverter.java](src/converter/CurrencyConverter.java) builds the Swing window. Enter an amount, select **From** and **To**, then click **Convert**. **Swap** exchanges the currencies and recalculates the same amount. Zero and decimals such as `.50` are valid. Blank, negative or nonnumeric input displays an error.
2. **Backend** — [MarketRates.java](src/converter/MarketRates.java) downloads quotes from Live-Rates. If Live-Rates is unreachable or has missing rates, it requests the [ECB daily reference rates](https://www.ecb.europa.eu/stats/eurofxref/eurofxref-daily.xml). Each feed uses one base currency (USD or EUR). The calculation is **entered amount × target units per base ÷ source units per base**. It rounds the final answer to two decimal places.
3. **Result** — The frontend fetches the answer on a background thread so the window stays responsive. It shows the amount and currency code alongside the live quote time in UTC or the ECB publication date. When two quotes are used, it shows the earlier time. If both lookups fail, check internet access and try again. The NetBeans Output panel logs the lookup errors.

[Currency.java](src/converter/Currency.java) supplies the same 11 choices in both dropdowns, with the country or region first. Choosing the same currency returns the amount rounded to two decimals without a network call. Rates are reused for 21 minutes. The first conversion after that interval requests a new download. A closed market can still return the last published quote.

## Open in NetBeans

Extract the ZIP, choose **File > Open Project**, select the **CurrencyConverter** folder and click **Run Project**. Use the default NetBeans JDK and an internet connection. The project uses only Java standard libraries.

## Submission files

- [Complete Java source](src/converter/) and NetBeans project files
- [Project report](Project%20Report.pdf) with the original INR conversion examples and test results
- [Application screenshots](screenshots/) covering valid amounts, rejected inputs, recovery, a network failure the daily-rate backup and the new Swap control
- [Private GitHub repository](https://github.com/plox-sumit/netbeans-inr-currency-converter)
