package org.smirnovav.tradinglib.enums;

public enum QuoteTimeUnits {
    MINUTE (1),
    HOUR (2),
    DAY (3);

    private int value;

    QuoteTimeUnits(int value) {
        this.value = value;
    }

    public int getValue() {
        return this.value;
    }

}
