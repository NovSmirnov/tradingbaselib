package org.smirnovav.tradinglib.securities;

import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class QuoteRow {

    private String ticker;

    private int timeframe;

    private int date;

    private String time;

    private double open;

    private double high;

    private double low;

    private double close;

    private int volume;

}
