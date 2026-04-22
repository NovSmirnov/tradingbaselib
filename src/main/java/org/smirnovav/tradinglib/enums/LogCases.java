package org.smirnovav.tradinglib.enums;

public enum LogCases {
    INFO ("[INFO]"),
    WARN ("[WARN]"),
    SCRIPT ("[SCRIPT]"),
    ERROR ("[ERROR]");

    private String value;

    LogCases(String value) {
        this.value = value;
    }

    public String getValue() {
        return this.value;
    }


}
