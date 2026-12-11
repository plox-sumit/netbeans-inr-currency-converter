# INR currency converter

Open the `CurrencyConverter` folder in NetBeans with **File > Open Project**. Select the project and click **Run Project**. It uses the default NetBeans JDK and has no external libraries.

Enter an amount in INR, choose a currency and click **Convert**. The app divides the amount by the predefined rate below and rounds the result to two decimal places.

| Currency | INR per unit |
| --- | ---: |
| USD | 83.00 |
| EUR | 90.00 |
| GBP | 105.00 |
| JPY | 0.55 |

For example, entering `830` and choosing USD gives `10.00 USD`. A blank field, a negative amount or text such as `abc` displays an error in the same window.

[CurrencyConverter.java](src/converter/CurrencyConverter.java) creates the Swing window, checks the input and displays the result. [Currency.java](src/converter/Currency.java) stores the four sample rates and performs the division.

The [screenshots folder](screenshots/) contains the valid conversion and invalid input examples. The [project report](Project%20Report.pdf) includes both screenshots and the demonstration steps.
