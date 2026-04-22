package org.smirnovav.tradinglib.indicators;

import com.tictactec.ta.lib.Core;
import com.tictactec.ta.lib.MAType;
import com.tictactec.ta.lib.MInteger;

import static org.smirnovav.tradinglib.indicators.IndicatorsUtils.normalizer;

public class SeriesIndicators {
    private SeriesIndicators() {}

    /**
     * Расчитывает скользящий максимум в массиве типа double с определенным периодом.
     *
     * @param closePrices        Массив с ценами закрытия котировки.
     * @param OPT_IN_TIME_PERIOD Скользящий период по которому расчитывается локальный максимум.
     * @return Массив с локальными максимумами.
     */
    public static double[] max(double[] closePrices, int OPT_IN_TIME_PERIOD) {
        MInteger outBegIdx = new MInteger();
        MInteger outNbElement = new MInteger();
        double[] outReal = new double[closePrices.length];
        int startIdx = 0;
        int endIdx = closePrices.length - 1;
        Core core = new Core();
        core.max(startIdx, endIdx, closePrices, OPT_IN_TIME_PERIOD, outBegIdx, outNbElement, outReal);

        double[] newArr = new double[outReal.length];
        for (int i = 0; i < outReal.length; i++) {
            if (i < OPT_IN_TIME_PERIOD - 1) {
                newArr[i] = 0;
            } else {
                newArr[i] = outReal[i - OPT_IN_TIME_PERIOD + 1];
            }
        }
        return newArr;
    }

    /**
     * Расчитывает скользящий минимум в массиве типа double с определенным периодом.
     *
     * @param closePrices        Массив с ценами закрытия котировки.
     * @param OPT_IN_TIME_PERIOD Скользящий период по которому расчитывается локальный минимум.
     * @return Массив с локальными минимумами.
     */
    public static double[] min(double[] closePrices, int OPT_IN_TIME_PERIOD) {
        MInteger outBegIdx = new MInteger();
        MInteger outNbElement = new MInteger();
        double[] outReal = new double[closePrices.length];
        int startIdx = 0;
        int endIdx = closePrices.length - 1;
        Core core = new Core();
        core.min(startIdx, endIdx, closePrices, OPT_IN_TIME_PERIOD, outBegIdx, outNbElement, outReal);

        double[] newArr = new double[outReal.length];
        for (int i = 0; i < outReal.length; i++) {
            if (i < OPT_IN_TIME_PERIOD - 1) {
                newArr[i] = 0;
            } else {
                newArr[i] = outReal[i - OPT_IN_TIME_PERIOD + 1];
            }
        }
        return newArr;
    }

    /**
     * Расчитывает скользящий показатель RSI с определенным периодом в массиве типа double.
     *
     * @param closePrices        Массив с ценами закрытия котировки.
     * @param OPT_IN_TIME_PERIOD Скользящий период по которому расчитывается индикатор RSI.
     * @return Массив сo значениями индикатора RSI.
     */
    public static double[] rsi(double[] closePrices, int OPT_IN_TIME_PERIOD) {
        MInteger outBegIdx = new MInteger();
        MInteger outNbElement = new MInteger();
        double[] outReal = new double[closePrices.length];
        int startIdx = 0;
        int endIdx = closePrices.length - 1;
        Core core = new Core();
        core.rsi(startIdx, endIdx, closePrices, OPT_IN_TIME_PERIOD, outBegIdx, outNbElement, outReal);
        return normalizer(outBegIdx, outNbElement, outReal);
    }

    /**
     * Расчёт скользящего индикатора ADX
     * @param highPrices Массив с максимумами свечей
     * @param lowPrices Массив с минимумами свечей
     * @param closePrices Массив с ценами закрытия свечей
     * @param period Период расчёта показателя
     * @return Массив с расчитанными значениями показателя
     */
    public static double[] adx(double[] highPrices, double[] lowPrices, double[] closePrices, int period) {
        MInteger outBegIdx = new MInteger();
        MInteger outNbElement = new MInteger();
        double[] outReal = new double[closePrices.length];
        int startIdx = 0;
        int endIdx = closePrices.length - 1;
        Core core = new Core();
        core.adx(startIdx, endIdx, highPrices, lowPrices, closePrices, period, outBegIdx, outNbElement, outReal);
        return normalizer(outBegIdx, outNbElement, outReal);
    }

    /**
     * Расчёт скользящего индикатора EMA.
     * @param closePrices Массив с ценами закрытия свечей (не обязательно закрытия, любыми).
     * @param period Период расчёта показателя.
     * @return Массив с расчитанными значениями показателя.
     */
    public static double[] ema(double[] closePrices, int period) {
        MInteger outBegIdx = new MInteger();
        MInteger outNbElement = new MInteger();
        double[] outReal = new double[closePrices.length];
        int startIdx = 0;
        int endIdx = closePrices.length - 1;
        Core core = new Core();
        core.ema(startIdx, endIdx, closePrices, period, outBegIdx, outNbElement, outReal);
        return normalizer(outBegIdx, outNbElement, outReal);
    }

    /**
     * Расчёт простой скользящей средней SMA.
     * @param closePrices Массив с ценами закрытия свечей (не обязательно закрытия, любыми).
     * @param period Период расчёта показателя.
     * @return Массив с расчитанными значениями показателя.
     */
    public static double[] sma(double[] closePrices, int period) {
        MInteger outBegIdx = new MInteger();
        MInteger outNbElement = new MInteger();
        double[] outReal = new double[closePrices.length];
        int startIdx = 0;
        int endIdx = closePrices.length - 1;
        Core core = new Core();
        core.sma(startIdx, endIdx, closePrices, period, outBegIdx, outNbElement, outReal);
        return normalizer(outBegIdx, outNbElement, outReal);
    }

    /**
     * Расчёт полос Болинджера
     * @param closePrices Массив с ценами закрытия свечей (не обязательно закрытия, любыми).
     * @param period Период расчёта показателя.
     * @param stDevUp Число средних отклонений для верхней границы полосы.
     * @param stDevDn Число средних отклонений для нижней границы полосы.
     * @param maType Тип скользящей средней.
     * @return Двумерный массив из трёх одномерных массивов [0] - граница верхней полосы, [1] - центральная скользящая средняя, [2] - граница нижней полосы.
     */
    public static double[][] bbands(double[] closePrices, int period, double stDevUp, double stDevDn, MAType maType) {
        MInteger outBegIdx = new MInteger();
        MInteger outNbElement = new MInteger();
        double[] outRealUpperBand = new double[closePrices.length];
        double[] outRealMiddleBand = new double[closePrices.length];
        double[] outRealLowerBand = new double[closePrices.length];
        int startIdx = 0;
        int endIdx = closePrices.length - 1;
        Core core = new Core();
        core.bbands(startIdx, endIdx, closePrices, period, stDevUp, stDevDn, maType, outBegIdx, outNbElement, outRealUpperBand, outRealMiddleBand, outRealLowerBand);
        double[][] bbandsArr = new double[3][outRealUpperBand.length];
        bbandsArr[0] = normalizer(outBegIdx, outNbElement, outRealUpperBand);
        bbandsArr[1] = normalizer(outBegIdx, outNbElement, outRealMiddleBand);
        bbandsArr[2] = normalizer(outBegIdx, outNbElement, outRealLowerBand);
        return bbandsArr;
    }

    /**
     * Расчет индикатора MACD
      * @param closePrices Массив с ценами закрытия свечей (не обязательно закрытия, любыми).
     * @param fastPeriod Период быстрой скользящей средней
     * @param slowPeriod Период медленной скользящей средней
     * @param signalPeriod Период сигнальной линии
     * @return Двумерный массив из трёх одномерных массивов [0] - основная линия MACD, [1] - сигнальная линия MACD, [2] - гистограмма MACD.
     */
    public static double[][] macd(double[] closePrices, int fastPeriod, int slowPeriod, int signalPeriod) {
        MInteger outBegIdx = new MInteger();
        MInteger outNbElement = new MInteger();
        double[] outMACD = new double[closePrices.length];
        double[] outMACDSignal = new double[closePrices.length];
        double[] outMACDHist = new double[closePrices.length];
        int startIdx = 0;
        int endIdx = closePrices.length - 1;
        Core core = new Core();
        core.macd(startIdx, endIdx, closePrices, fastPeriod, slowPeriod, signalPeriod, outBegIdx, outNbElement, outMACD, outMACDSignal, outMACDHist);
        double[][] macdArr = new double[3][outMACD.length];
        macdArr[0] = normalizer(outBegIdx, outNbElement, outMACD);
        macdArr[1] = normalizer(outBegIdx, outNbElement, outMACDSignal);
        macdArr[2] = normalizer(outBegIdx, outNbElement, outMACDHist);
        return macdArr;
    }

    /**
     * Расчёт индикатора ATR
     * @param highPrices Массив с наивысшими ценами свечей.
     * @param lowPrices Массив с самыми низкими ценами свечей.
     * @param closePrices Массив с ценами закрытия свечей.
     * @param period Период расчёта показателя.
     * @return Массив со значениями индикатора ATR
     */
    public static double[] atr(double[] highPrices, double[] lowPrices, double[] closePrices, int period) {
        MInteger outBegIdx = new MInteger();
        MInteger outNbElement = new MInteger();
        double[] outReal = new double[highPrices.length];
        int startIdx = 0;
        int endIdx = highPrices.length - 1;
        Core core = new Core();
        core.atr(startIdx, endIdx, highPrices, lowPrices, closePrices, period, outBegIdx, outNbElement, outReal);
        return normalizer(outBegIdx, outNbElement, outReal);
    }

    /**
     * Индикатор SAR для торголовли по параболику.
     * @param highPrices Максимумы свечей.
     * @param lowPrices Минимумы свечей.
     * @param accel Ускорение индикатора
     * @param max Максимальное значение индикатора
     * @return Одномерный массив со значениями индикатора SAR.
     */
    public static double[] parabolicSAR(double[] highPrices, double[] lowPrices, double accel, double max) {
        MInteger outBegIdx = new MInteger();
        MInteger outNbElement = new MInteger();
        double[] outReal = new double[highPrices.length];
        int startIdx = 0;
        int endIdx = highPrices.length - 1;
        Core core = new Core();
        core.sar(startIdx, endIdx, highPrices, lowPrices, accel, max, outBegIdx, outNbElement, outReal);
//        return outReal;

        return normalizer(outBegIdx, outNbElement, outReal);

    }

    /**
     * Метод для расчёта верхней границы ценового канала, который обозначен в процентах от скользящей средней.
     * @param ma Массив со значениями скользящей средней.
     * @param pers Размер верхней границы ценового канала в процентах.
     * @return Массив со значениями верхней границы ценового канала.
     */
    public static double[] upperChnlBorder (double[] ma, double pers) {
        double[] newLine = new double[ma.length];
        for (int i = 0; i < ma.length; i++) {
            newLine[i] = ma[i] * ((100 + pers) / 100);
        }
        return newLine;
    }

    /**
     * Метод для расчёта нижней границы ценового канала, который обозначен в процентах от скользящей средней.
     * @param ma Массив со значениями скользящей средней.
     * @param pers Размер нижней границы ценового канала в процентах.
     * @return Массив со значениями нижней границы ценового канала.
     */
    public static double[] lowerChnlBorder (double[] ma, double pers) {
        double[] newLine = new double[ma.length];
        for (int i = 0; i < ma.length; i++) {
            newLine[i] = ma[i] * ((100 - pers) / 100);
        }
        return newLine;
    }
}
