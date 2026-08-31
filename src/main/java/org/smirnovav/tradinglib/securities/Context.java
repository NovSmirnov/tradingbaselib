package org.smirnovav.tradinglib.securities;

import org.smirnovav.tradinglib.enums.LogCases;
import org.smirnovav.tradinglib.securities.contextinterfaces.*;
import org.smirnovav.tradinglib.utils.DateTimeUtils;

import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

public class Context {

    private int startBar;
    private int finishBar;
    private boolean isOptimisation;
    private boolean isForwardOptimisation;
    private double commission;
    private String logCollector;

    private HashMap<String, Security> securityCash;

    private HashMap<String, double[]> doubleArrayCash;
    private HashMap<String, double[][]> doubleDoubleArrayCash;
    private HashMap<String, int[]> intArrayCash;
    private HashMap<String, boolean[]> boolArrayCash;
    private HashMap<String, Double> doubleCash;
    private HashMap<String, Integer> intCash;
    private HashMap<String, Boolean> boolCash;

    public int getStartBar() {
        return startBar;
    }

    public int getFinishBar() {
        return finishBar;
    }

    public boolean isOptimisation() {
        return isOptimisation;
    }

    public boolean isForwardOptimisation() {
        return isForwardOptimisation;
    }

    public double getCommission() {
        return commission;
    }

    public HashMap<String, Security> getSecurityCash() {
        return securityCash;
    }

    public HashMap<String, double[]> getDoubleArrayCash() {
        return doubleArrayCash;
    }

    public HashMap<String, double[][]> getDoubleDoubleArrayCash() {
        return doubleDoubleArrayCash;
    }

    public HashMap<String, int[]> getIntArrayCash() {
        return intArrayCash;
    }

    public HashMap<String, boolean[]> getBoolArrayCash() {
        return boolArrayCash;
    }

    public HashMap<String, Double> getDoubleCash() {
        return doubleCash;
    }

    public HashMap<String, Integer> getIntCash() {
        return intCash;
    }

    public HashMap<String, Boolean> getBoolCash() {
        return boolCash;
    }

    public Context(int startBar, int finishBar, boolean isOptimisation, boolean isForwardOptimisation) {
        doubleArrayCash = new HashMap<>();
        doubleDoubleArrayCash = new HashMap<>();
        intArrayCash = new HashMap<>();
        boolArrayCash = new HashMap<>();
        doubleCash = new HashMap<>();
        intCash = new HashMap<>();
        boolCash = new HashMap<>();
        this.startBar = startBar;
        this.finishBar = finishBar;
        this.isOptimisation = isOptimisation;
        this.isForwardOptimisation = isForwardOptimisation;
        this.commission = 0;
        logCollector = "";

    }

    public Security getData(String security, String[] parameters, SecurityOperator maker) {
        StringBuilder builder = new StringBuilder();
        builder.append(security);
        for (String str : parameters) {
            builder.append(str);
        }
        String key = builder.toString();
        if (securityCash.containsKey(key)) {
            return securityCash.get(key);
        } else {
            Security result = maker.getSecurity();
            securityCash.put(key, result);
            return result;
        }
    }

    public double[] getData(String ind, String[] parameters, DoubleArrayOperator maker) {
        StringBuilder builder = new StringBuilder();
        builder.append(ind);
        for (String str : parameters) {
            builder.append(str);
        }
        String key = builder.toString();
        if (doubleArrayCash.containsKey(key)) {
            return doubleArrayCash.get(key);
        } else {
            double[] result = maker.getList();
            doubleArrayCash.put(key, result);
            return result;
        }
    }

    public double[][] getData(String ind, String[] parameters, DoubleDoubleArrayOperator maker) {
        StringBuilder builder = new StringBuilder();
        builder.append(ind);
        for (String str : parameters) {
            builder.append(str);
        }
        String key = builder.toString();
        if (doubleDoubleArrayCash.containsKey(key)) {
            return doubleDoubleArrayCash.get(key);
        } else {
            double[][] result = maker.getList();
            doubleDoubleArrayCash.put(key, result);
            return result;
        }
    }

    public int[] getData(String ind, String[] parameters, IntegerArrayOperator maker) {
        StringBuilder builder = new StringBuilder();
        builder.append(ind);
        for (String str : parameters) {
            builder.append(str);
        }
        String key = builder.toString();
        if (intArrayCash.containsKey(key)) {
            return intArrayCash.get(key);
        } else {
            int[] result = maker.getList();
            intArrayCash.put(key, result);
            return result;
        }
    }

    public boolean[] getData(String ind, String[] parameters, BooleanArrayOperator maker) {
        StringBuilder builder = new StringBuilder();
        builder.append(ind);
        for (String str : parameters) {
            builder.append(str);
        }
        String key = builder.toString();
        if (boolArrayCash.containsKey(key)) {
            return boolArrayCash.get(key);
        } else {
            boolean[] result = maker.getList();
            boolArrayCash.put(key, result);
            return result;
        }
    }

    public double getData(String ind, String[] parameters, DoubleSupplier maker) {
        StringBuilder builder = new StringBuilder();
        builder.append(ind);
        for (String str : parameters) {
            builder.append(str);
        }
        String key = builder.toString();
        if (doubleCash.containsKey(key)) {
            return doubleCash.get(key);
        } else {
            double result = maker.getAsDouble();
            doubleCash.put(key, result);
            return result;
        }
    }

    public int getData(String ind, String[] parameters, Supplier<Integer> maker) {
        StringBuilder builder = new StringBuilder();
        builder.append(ind);
        for (String str : parameters) {
            builder.append(str);
        }
        String key = builder.toString();
        if (intCash.containsKey(key)) {
            return intCash.get(key);
        } else {
            int result = maker.get();
            intCash.put(key, result);
            return result;
        }
    }

    public boolean getData(String ind, String[] parameters, BooleanSupplier maker) {
        StringBuilder builder = new StringBuilder();
        builder.append(ind);
        for (String str : parameters) {
            builder.append(str);
        }
        String key = builder.toString();
        if (boolCash.containsKey(key)) {
            return boolCash.get(key);
        } else {
            boolean result = maker.getAsBoolean();
            boolCash.put(key, result);
            return result;
        }
    }

    public void setStartBar(int startBar) {
        this.startBar = startBar;
    }

    public void setFinishBar(int finishBar) {
        this.finishBar = finishBar;
    }

    public void setCommission(double commission) {
        this.commission = commission;
    }

    public void log(String message, LogCases logCases) {
        logCollector = logCollector + "[" + DateTimeUtils.getFormattedDateTime(new GregorianCalendar()) + "] " +
                logCases.getValue() + " " + message + "\n";
        System.out.println(logCases.getValue());
    }

    public String getLog() {
        return logCollector;
    }

    public void cleanLog() {
        logCollector = "";
    }


}
