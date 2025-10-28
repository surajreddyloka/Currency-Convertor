import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class CurrencyConverter {
    private static final String API_KEY = "YOUR_API_KEY_HERE"; // Replace with your key

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter base currency code (e.g., USD): ");
        String base = sc.next().toUpperCase();

        System.out.print("Enter target currency code (e.g., EUR): ");
        String target = sc.next().toUpperCase();

        System.out.print("Enter amount in " + base + ": ");
        double amount = sc.nextDouble();

        try {
            double rate = fetchExchangeRate(base, target);
            double converted = amount * rate;
            System.out.printf(
                "\n%.2f %s = %.2f %s (1 %s = %.4f %s)%n",
                amount, base, converted, target, base, rate, target
            );
        } catch (Exception e) {
            System.err.println("Error during conversion: " + e.getMessage());
        }

        sc.close();
    }

    private static double fetchExchangeRate(String base, String target) throws Exception {
        String urlStr = "https://v6.exchangerate-api.com/v6/" + API_KEY + "/latest/" + base;
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        int code = conn.getResponseCode();
        if (code != 200) {
            throw new RuntimeException("API response code: " + code);
        }

        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        JsonObject json = JsonParser.parseReader(in).getAsJsonObject();
        in.close();

        String result = json.get("result").getAsString();
        if (!"success".equalsIgnoreCase(result)) {
            throw new RuntimeException("API returned error: " + result);
        }

        JsonObject rates = json.getAsJsonObject("conversion_rates");
        if (!rates.has(target)) {
            throw new RuntimeException("Target currency not found: " + target);
        }

        return rates.get(target).getAsDouble();
    }
}
