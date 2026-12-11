# INR currency converter

Open the CurrencyConverter folder with **File > Open Project** in NetBeans and click **Run Project**. The app uses the default NetBeans JDK and needs an internet connection to get quotes.

Enter an amount in Indian rupees, select a destination and click **Convert**. Each choice lists the country or region first, for example **Japan - Japanese yen (JPY)** and **Euro area - Euro (EUR)**. The result shows two decimal places. The time beside Live-Rates is the market quote time in UTC.

[MarketRates.java](src/converter/MarketRates.java) reads the [Live-Rates XML feed](https://github.com/Live-Rates/live-rates.com). It divides the INR amount by the INR price of one US dollar, then multiplies by the target currency units per dollar. For a cross rate, the app shows the earlier of the two quote times.

The keyless feed allows three requests per hour per IP. The app reuses a download for 21 minutes within the same run. The next conversion after that fetches new quotes. When markets close, the feed may return the last market quote. A failed lookup shows an error; blank, negative and nonnumeric amounts also show an error.

See the [project report](Project%20Report.pdf) and [screenshots](screenshots/) for a worked example.
