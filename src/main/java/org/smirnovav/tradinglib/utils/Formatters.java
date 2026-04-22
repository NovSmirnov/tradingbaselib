package org.smirnovav.tradinglib.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Formatters {

    private Formatters() {

    }

    public static String getRoundingStringNumber(double number, int symbolsAfterZero) {
        if (Double.isNaN(number)) {
            return "NaN";
        } else if (Double.isInfinite(number)) {
            return "Infinite";
        } else {
            BigDecimal bigDecimal = new BigDecimal(number).setScale(symbolsAfterZero, RoundingMode.HALF_UP);
            return bigDecimal.toString();
        }
    }

    /**
     * Подготавливает число для вывода: сначала округляет до нужного количества символов, затем подрезает лишние нули
     * после запятой, заменяет точку на звпятую и переводит в строчное значение
     * @param number Обрабатываемое число
     * @param symbolsAfterZero Количество цифр после запятой до которого проводится округление
     * @return Подготовленное для вывода число в виде строки
     */
    public static String prepareNumberForOutput(double number, int symbolsAfterZero) {
        BigDecimal bigDecimal = new BigDecimal(number).setScale(symbolsAfterZero, RoundingMode.HALF_UP);
//        BigDecimal newNumber = bigDecimal.stripTrailingZeros();
        return bigDecimal.toString().replace(".", ",");
    }

    public static String cutRightZeros(double number) {
        String[] twoParts = String.valueOf(number).split("\\.");
        if (twoParts[1].equals("0")) {
            return String.valueOf((int) number);
        } else {
            char[] chars = (twoParts[1]).toCharArray();
            for (int i = twoParts[1].length() - 1; i >= 0; i--) {
                if (chars[i] != '0') {
                    char[] newChars = new char[i + 1];
                    for (int j = 0; j <= i; j++) {
                        newChars[j] = chars[j];
                    }
                    String secondPart = String.valueOf(newChars);
                    return twoParts[0] + "." + secondPart;
                }
            }
            return String.valueOf((int) number);
        }
    }


    public static String getDealsLogNumber(double number, int digitsAfterPoint) {
        double roundingNumber = new BigDecimal(number).setScale(digitsAfterPoint, RoundingMode.HALF_UP).doubleValue();
        String cuttingNumber = cutRightZeros(roundingNumber);
        return cuttingNumber.replace(".", ",");
    }

}
