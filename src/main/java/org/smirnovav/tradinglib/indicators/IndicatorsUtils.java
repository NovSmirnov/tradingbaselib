package org.smirnovav.tradinglib.indicators;

import com.tictactec.ta.lib.MInteger;

public class IndicatorsUtils {
    private IndicatorsUtils() {}


    /**
     * Метод для переноса нулевых значений массива outReal из конца в начало.
     * @param outBegIdx число нулей, которое нужно перенести из конца в начало (разгонный отрезок индекса).
     * @param outNbElement количество заполненных значений индикатора в массиве.
     * @param outReal итоговый массив возвращаемый методом из библиотеки TA lib.
     * @return Итоговый массив с нулями переведенными из конца в начало.
     */
    public static double[] normalizer(MInteger outBegIdx, MInteger outNbElement, double[] outReal) {
        double[] newArr = new double[outReal.length];
        for (int i = 0; i < outBegIdx.value; i++) {
            newArr[i] = outReal[outNbElement.value + i];
        }
        for (int i = outBegIdx.value; i < outReal.length; i++) {
            newArr[i] = outReal[i - outBegIdx.value];
        }
        return newArr;
    }



}
