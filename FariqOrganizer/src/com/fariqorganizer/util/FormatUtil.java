package com.fariqorganizer.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Utilitas pemformatan mata uang Rupiah.
 */
public class FormatUtil {

    private static final NumberFormat RUPIAH = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    public static String formatRupiah(BigDecimal amount) {
        if (amount == null) {
            return "Rp0";
        }
        return RUPIAH.format(amount);
    }
}
