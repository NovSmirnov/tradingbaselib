package org.smirnovav.tradinglib.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class MathUtils {

    private MathUtils() {

    }

    public static double getDoubleAverage(double[] doubleArray) {
        double sum = 0;
        for (double value : doubleArray) {
            sum += value;
        }
        return sum / doubleArray.length;
    }

    public static double getListIntegerAverage(List<Integer> integerList) {
        double sum = 0;
        for (double value : integerList) {
            sum += value;
        }
        return sum / integerList.size();
    }

    /**
     * Рассчитывает корректирующий коэффициент на основе списка финансовых результатов стратегии оптимизации на заданном
     * периоде. Чем ближе показатель к 1, тем стабильнее работа алгоритма, чем ближе к 0, тем она менее стабильна.
     * @param profits Список финансовых результатов (прибыль или убыток) за период оптимизации и тестирования
     * @return Корректирующий коэффициент. Используется для коррекции финансового результата за период
     */
    public static double getCorrectionFactor(List<BigDecimal> profits) { // Второй вариант
        double sum = 0;
        double[] profitsArray = new double[profits.size()]; // Массив значений недельной прибыли
        for (int i = 0; i < profits.size(); i++) {
            sum += profits.get(i).doubleValue();
            profitsArray[i] = profits.get(i).doubleValue();
        }

        double[] profitsGrown = new double[profits.size()]; // Массив отображающий рост прибыли (накопительный итог)
        profitsGrown[0] = profitsArray[0];
        double currentSum = profitsGrown[0];
        for (int i = 1; i < profits.size(); i++) {
            currentSum += profitsArray[i];
            profitsGrown[i] = currentSum;
        }

        double average = sum / profits.size(); // Среднее значение недельного изменения

        double[] linearProfitsGrown = new double[profits.size()]; // Массив отображающий значения линейной функции
        linearProfitsGrown[0] = profitsGrown[0];
        currentSum = linearProfitsGrown[0];
        for (int i = 1; i < profits.size(); i++) {
            currentSum += average;
            linearProfitsGrown[i] = currentSum;
        }

        double differences2Sum = 0;
        for (int i = 0; i < profits.size(); i++) {
            differences2Sum += ((linearProfitsGrown[i] - profitsGrown[i]) * (linearProfitsGrown[i] - profitsGrown[i]));
        }

        double sigma = Math.sqrt(differences2Sum / profits.size());
        double correctionFactor = 1 - Math.abs(sigma / profitsGrown[profits.size() - 1]);

        if (correctionFactor > 0) {
            return correctionFactor;
        } else {
            return 0;
        }
    }

    public static BigDecimal getAverage(List<BigDecimal> values) {
        BigDecimal sum = getSum(values);
        return sum.divide(BigDecimal.valueOf(values.size()), RoundingMode.HALF_UP);
    }

    public static BigDecimal getSum(List<BigDecimal> values) {
        BigDecimal sum = BigDecimal.valueOf(0);
        for (BigDecimal value : values) {
            sum = sum.add(value);
        }
        return sum;
    }

    public static int getIntSum(List<Integer> values) {
        int sum = 0;
        for (Integer value : values) {
            sum += value;
        }
        return sum;
    }

    public static BigDecimal getAverageFromDoubleArray(double[] array) {
        double sum = 0;
        for (double value : array) {
            sum += value;
        }
        return BigDecimal.valueOf(sum / array.length);
    }

    /**
     * Считает среднее значение в списке, но выбрасыает из расчета условные бесконечные значения (деление на 0)
     * @param values Список BigDecimal
     * @return Среднее значение, либо 10000, 20000, 30000 в зависимости от процента бесконечных значений более 20%,
     * 35%, 50%. Бесконечное значение в исходных данных обозначается как 10000.
     */
    public static BigDecimal getAverageWithoutUniverses(List<BigDecimal> values) {
        // Бесконечное значение значится как 10000
        int numberOfRealTerms = 0;
        BigDecimal sum = BigDecimal.valueOf(0);
        for (BigDecimal value : values) {
            if (value.intValue() != 10000) {
                sum = sum.add(value);
                numberOfRealTerms++;
            }
        }
        if ((double) numberOfRealTerms / values.size() < 0.2) {
            return BigDecimal.valueOf(10000);
        } else if ((double) numberOfRealTerms / values.size() < 0.35) {
            return BigDecimal.valueOf(20000);
        } else if ((double) numberOfRealTerms / values.size() < 0.5) {
            return BigDecimal.valueOf(30000);
        }

        return sum.divide(BigDecimal.valueOf(numberOfRealTerms), RoundingMode.HALF_UP).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Метод декомпрессии массива с рассчитанным индикатором технического анализа и крупного таймфрейма в более мелкий
     * @param indicator Массив с рассчитанным индикатором технического анализа
     * @param newNumberOfBars Количесто баров до которого нужно "разжать" индикатор
     * @return Массив с разжатым индикатором технического анализа
     */
    public static double[] decompressIndicator(double[] indicator, int newNumberOfBars) {

        double[] finalArray = new double[newNumberOfBars];
        if (newNumberOfBars >= indicator.length) {
            int counter = 0;
            int multiplier = BigDecimal.valueOf(((double) newNumberOfBars / indicator.length)).setScale(0, RoundingMode.DOWN).intValue();
            int rem = newNumberOfBars % indicator.length;
            for (int i = 0; i < indicator.length; i++) {
                if (i < rem) {
                    finalArray[counter] = indicator[i];
                    counter++;
                }
                for (int j = 0; j < multiplier; j++) {
                    finalArray[counter] = indicator[i];
                    counter++;
                }
            }
        }
        return finalArray;
    }

}
