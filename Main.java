import org.json.JSONObject;
import org.json.JSONException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.math.BigInteger;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.*;

public class Main {

    // Convert string number in given base to decimal
    private static BigInteger convertToDecimal(String value, int base) {
        return new BigInteger(value, base);
    }

    // Lagrange interpolation with BigDecimal
    private static BigDecimal[] lagrangeInterpolation(BigDecimal[] x, BigDecimal[] y, int k) {
        BigDecimal[] coeffs = new BigDecimal[k]; 
        Arrays.fill(coeffs, BigDecimal.ZERO);

        MathContext mc = new MathContext(50); // 50-digit precision

        for (int i = 0; i < k; i++) {
            BigDecimal[] term = new BigDecimal[k];
            Arrays.fill(term, BigDecimal.ZERO);
            term[0] = BigDecimal.ONE;

            BigDecimal denom = BigDecimal.ONE;

            for (int j = 0; j < k; j++) {
                if (i != j) {
                    denom = denom.multiply(x[i].subtract(x[j], mc), mc);

                    for (int t = k - 1; t >= 1; t--) {
                        term[t] = term[t - 1].subtract(term[t].multiply(x[j], mc), mc);
                    }
                    term[0] = term[0].negate().multiply(x[j], mc);
                }
            }

            BigDecimal factor = y[i].divide(denom, mc);
            for (int t = 0; t < k; t++) {
                coeffs[t] = coeffs[t].add(factor.multiply(term[t], mc), mc);
            }
        }
        return coeffs;
    }

    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: java Main <input.json>");
            return;
        }

        String filename = args[0];
        try {
            String content = new String(Files.readAllBytes(Paths.get(filename)));
            JSONObject json = new JSONObject(content);

            JSONObject keys = json.getJSONObject("keys");
            int n = keys.getInt("n");
            int k = keys.getInt("k");

            BigDecimal[] x = new BigDecimal[k];
            BigDecimal[] y = new BigDecimal[k];

            int idx = 0;
            for (String key : json.keySet()) {
                if (key.equals("keys")) continue;
                if (idx >= k) break;

                JSONObject root = json.getJSONObject(key);
                int base = Integer.parseInt(root.getString("base"));
                String value = root.getString("value");

                BigInteger decimalValue = convertToDecimal(value, base);

                x[idx] = new BigDecimal(key);
                y[idx] = new BigDecimal(decimalValue);
                idx++;
            }

            BigDecimal[] coeffs = lagrangeInterpolation(x, y, k);

            // Print only the constant term (c)
            System.out.println(coeffs[0].toPlainString());

        } catch (IOException | JSONException e) {
            e.printStackTrace();
        }
    }
}