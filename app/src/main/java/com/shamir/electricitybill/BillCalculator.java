package com.shamir.electricitybill;

import java.util.Locale;

public class BillCalculator {

    // Rates in RM per kWh (sen / 100)
    public static final double RATE_BLOCK_1 = 0.218; // 1 - 200 kWh
    public static final double RATE_BLOCK_2 = 0.334; // 201 - 300 kWh
    public static final double RATE_BLOCK_3 = 0.516; // 301 - 600 kWh
    public static final double RATE_BLOCK_4 = 0.546; // 601 - 1000 kWh

    // Total charges based on the block rates
    public static double calculateTotal(int units) {
        double total;

        if (units <= 200) {
            total = units * RATE_BLOCK_1;
        } else if (units <= 300) {
            total = (200 * RATE_BLOCK_1)
                    + ((units - 200) * RATE_BLOCK_2);
        } else if (units <= 600) {
            total = (200 * RATE_BLOCK_1)
                    + (100 * RATE_BLOCK_2)
                    + ((units - 300) * RATE_BLOCK_3);
        } else {
            total = (200 * RATE_BLOCK_1)
                    + (100 * RATE_BLOCK_2)
                    + (300 * RATE_BLOCK_3)
                    + ((units - 600) * RATE_BLOCK_4);
        }
        return total;
    }

    // Final cost = total - (total * rebate %)
    public static double calculateFinal(double total, int rebatePercent) {
        return total - (total * rebatePercent / 100.0);
    }

    // Format money as "RM 30.40"
    public static String formatRM(double amount) {
        return String.format(Locale.US, "RM %.2f", amount);
    }
}