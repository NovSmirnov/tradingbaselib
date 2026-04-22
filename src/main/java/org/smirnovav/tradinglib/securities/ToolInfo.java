package org.smirnovav.tradinglib.securities;

import lombok.Getter;
import lombok.ToString;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


@Getter
@ToString
public class ToolInfo {
    private final String ticker; //Тикер инструмента, например GAZR или Eu
    private final double commissionInQuoteUnits; // Комиссия за сделку в единицах котировки
    private final double initialMargin; // Гарантийное обеспечение в рублях
    private final double oneMinimalQuoteUnitsPrice; // Цена одной целой единицы котировки инструмента в рублях
    private final double minPriceStep; // Минимальный шаг цены
    private final int numbersAfterPoint; // Количество знаков после запятой

    public ToolInfo(String ticker, double commissionInQuoteUnits, double initialMargin, double oneMinimalQuoteUnitsPrice,
                    double minPriceStep) {
        this.ticker = ticker;
        this.commissionInQuoteUnits = commissionInQuoteUnits;
        this.initialMargin = initialMargin;
        this.oneMinimalQuoteUnitsPrice = oneMinimalQuoteUnitsPrice;
        this.minPriceStep = minPriceStep;
        this.numbersAfterPoint = getNumbersAfterPoint(minPriceStep);
    }

    private int getNumbersAfterPoint(double minPriceStep) {
        String numberStr = String.valueOf(minPriceStep);
        if (numberStr.contains(".")) {
            String[] parts = numberStr.split("\\.");
            if (parts[1].length() <= 5 && parts[1].length() != 1) {
                return parts[1].length();
            } else if (parts[1].length() == 1) {
                if (parts[1].equals("0")) {
                    return 0;
                } else {
                    return 1;
                }
            } else {
                return 5;
            }
        } else {
            return 0;
        }
    }

        public static List<ToolInfo> loadToolsList(String filePath) {
        List<ToolInfo> toolsList = new ArrayList<>();
        try(BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            List<String> lines = reader.lines().toList();
            for (String line : lines) {
                String[] data = line.split(";");
                String ticker = data[0];
                double commissionInQuoteUnits = Double.parseDouble(data[1].replace(",", "."));
                double initialMargin = Double.parseDouble(data[2].replace(",", "."));
                double oneMinimalQuoteUnitsPrice = Double.parseDouble(data[3].replace(",", "."));
                double minPriceStep = Double.parseDouble(data[4].replace(",", "."));
                ToolInfo unit = new ToolInfo(ticker, commissionInQuoteUnits, initialMargin, oneMinimalQuoteUnitsPrice,
                        minPriceStep);
                toolsList.add(unit);
            }
        } catch (IOException e) {
//            Main.toLog("Не удалось найти файл с информацией по инструментам по сохраненному пути", LogCases.WARN);
            e.printStackTrace();
        }
        return toolsList;
    }
}
