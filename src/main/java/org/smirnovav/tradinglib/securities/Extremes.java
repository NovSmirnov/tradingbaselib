package org.smirnovav.tradinglib.securities;

import org.smirnovav.tradinglib.utils.DateTimeUtils;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;

public class Extremes {
    private double maxDrawdown;
    private double maxFixedDrawdown;
    private Calendar dayOfMaxDrawdown;
    private Calendar dayOfFixedMaxDrawdown;

    private double maxDrawdownPrc;
    private Calendar dayOfMaxDrawdownPrc;

    private double maxResult;
    private double maxFixedResult;
    private Calendar dayOfMaxResult;
    private Calendar dayOfFixedMaxResult;


    public double getMaxDrawdown() {
        return maxDrawdown;
    }

    public double getMaxFixedDrawdown() {
        return maxFixedDrawdown;
    }

    public Calendar getDayOfMaxDrawdown() {
        return dayOfMaxDrawdown;
    }

    public Calendar getDayOfFixedMaxDrawdown() {
        return dayOfFixedMaxDrawdown;
    }

    public double getMaxDrawdownPrc() {
        return maxDrawdownPrc;
    }

    public Calendar getDayOfMaxDrawdownPrc() {
        return dayOfMaxDrawdownPrc;
    }

    public double getMaxResult() {
        return maxResult;
    }

    public double getMaxFixedResult() {
        return maxFixedResult;
    }

    public Calendar getDayOfMaxResult() {
        return dayOfMaxResult;
    }

    public Calendar getDayOfFixedMaxResult() {
        return dayOfFixedMaxResult;
    }

    public void execute(List<Position> positions) {
        double generalResult = 0;
        double currentDrawdown = 0;
        double currentFixedDrawdown = 0;
        double currentMaxValue = 0;
        double maxGeneralNonFixedResult = 0;
        double currentNonFixedMaxValue = 0;
        double generalResultPrc = 0;
        double currentDrawdownPrc = 0;
        double currentMaxValuePrc = 0;
        if (positions.size() == 0) {
            return;
        }

        for (int i = 0; i < positions.size() - 1; i++) {
            double posResult = !positions.get(i).isActive() ? positions.get(i).getPositionProfitWithoutCommissionForLastBar() -
                    positions.get(i).getEntryCommission() - positions.get(i).getExitCommission() :
                    positions.get(i).getPositionProfitWithoutCommissionForLastBar() - positions.get(i).getEntryCommission();

            double posResultPrc = !positions.get(i).isActive() ? (positions.get(i).getPositionProfitWithoutCommissionForLastBar() -
                    positions.get(i).getEntryCommission() - positions.get(i).getExitCommission()) / positions.get(i).getEntryPrice() * 100 :
                    (positions.get(i).getPositionProfitWithoutCommissionForLastBar() - positions.get(i).getEntryCommission()) / positions.get(i).getEntryPrice() * 100;

            generalResult += posResult;
            if (currentMaxValue < generalResult) {
                currentMaxValue = generalResult;
                dayOfFixedMaxResult = DateTimeUtils.getStartDateOfPosition(positions.get(i));
            }

            maxGeneralNonFixedResult = generalResult + positions.get(i + 1).calculateMfe();
            if (currentNonFixedMaxValue < maxGeneralNonFixedResult) {
                currentNonFixedMaxValue = maxGeneralNonFixedResult;
                dayOfMaxResult = DateTimeUtils.getStartDateOfPosition(positions.get(i + 1));
            }

            generalResultPrc += posResultPrc;
            if (currentMaxValuePrc < generalResultPrc) {
                currentMaxValuePrc = generalResultPrc;
            }

            currentDrawdown = generalResult - currentMaxValue + positions.get(i + 1).calculateMae();

            if (currentDrawdown < maxDrawdown) {
                maxDrawdown = currentDrawdown;
                dayOfMaxDrawdown = DateTimeUtils.getStartDateOfPosition(positions.get(i + 1));
            }

            currentDrawdownPrc = generalResultPrc - currentMaxValuePrc + positions.get(i + 1).calculateMaePrc();

            if (currentDrawdownPrc < maxDrawdownPrc) {
                maxDrawdownPrc = currentDrawdownPrc;
                dayOfMaxDrawdownPrc = DateTimeUtils.getStartDateOfPosition(positions.get(i + 1));
            }


            currentFixedDrawdown = generalResult - currentMaxValue;
            if (currentFixedDrawdown < maxFixedDrawdown) {
                maxFixedDrawdown = currentFixedDrawdown;
                dayOfFixedMaxDrawdown = DateTimeUtils.getStartDateOfPosition(positions.get(i));
            }
            if (i == positions.size() - 1) {
                posResult = !positions.get(i + 1).isActive() ? positions.get(i  +1).getPositionProfitWithoutCommissionForLastBar() -
                        positions.get(i + 1).getEntryCommission() - positions.get(i + 1).getExitCommission() :
                        positions.get(i  +1).getPositionProfitWithoutCommissionForLastBar() - positions.get(i + 1).getEntryCommission();
                generalResult += posResult;
                if (currentMaxValue < generalResult) {
                    currentMaxValue = generalResult;
                }
                currentFixedDrawdown = generalResult - currentMaxValue;
                if (currentFixedDrawdown < maxFixedDrawdown) {
                    maxFixedDrawdown = currentFixedDrawdown;
                    dayOfFixedMaxDrawdown = DateTimeUtils.getStartDateOfPosition(positions.get(i + 1));
                }
            }
        }
        maxDrawdown = maxDrawdown - positions.get(0).getExitCommission();
        maxFixedResult = currentMaxValue;
        maxResult = currentNonFixedMaxValue;

        if (this.dayOfMaxDrawdown == null) {
            this.dayOfMaxDrawdown = new GregorianCalendar(1, Calendar.JANUARY, 1);
        }
        if (this.dayOfFixedMaxDrawdown == null) {
            this.dayOfFixedMaxDrawdown = new GregorianCalendar(1, Calendar.JANUARY, 1);
        }
        if (this.dayOfMaxDrawdownPrc == null) {
            this.dayOfMaxDrawdownPrc = new GregorianCalendar(1, Calendar.JANUARY, 1);
        }
        if (this.dayOfMaxResult == null) {
            this.dayOfMaxResult = new GregorianCalendar(1, Calendar.JANUARY, 1);
        }
        if (this.dayOfFixedMaxResult == null) {
            this.dayOfFixedMaxResult = new GregorianCalendar(1, Calendar.JANUARY, 1);
        }
    }

}
