package org.smirnovav.tradinglib.securities;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class Quote {

    /**
     * Массив с тикерами котировки.
     */
    private String[] ticker;

    /**
     * Массив с таймфреймом котировки.
     */
    private int[] timeframe;

    /**
     * Массив с датами котировки
     */
    private int[] date;

    /**
     * Массив со временем котировки
     */
    private String[] time;

    /**
     * Массив ценами открытия котировки.
     */
    private double[] open;

    /**
     * Массив с наибольшими значениями цены свеч котировки.
     */
    private double[] high;

    /**
     * Массив с наименьшими значениями цены свеч котировки.
     */
    private double[] low;

    /**
     * Массив с ценами закрытия свеч котировки.
     */
    private double[] close;

    /**
     * Массив с объёмами свеч котировки
     */
    private int[] volume;

    /**
     * Заголовок файла котировки для вывода
     */
    private final String quoteHeader = "<TICKER>,<PER>,<DATE>,<TIME>,<OPEN>,<HIGH>,<LOW>,<CLOSE>,<VOL>";



}
