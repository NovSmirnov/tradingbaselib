package org.smirnovav.tradinglib.utils;

import org.smirnovav.tradinglib.securities.Position;
import org.smirnovav.tradinglib.securities.Security;

import java.util.Arrays;
import java.util.List;

public class FinancialUtils {
    private FinancialUtils() {

    }


    public static double getPositionProfitForLastBar(Position position) {
        if (!position.isActive()) {
            if (position.isLong()) {
                return (position.getClosePrice() - position.getEntryPrice()) * position.getNumberOfLots();
            } else {
                return (position.getEntryPrice() - position.getClosePrice())  * position.getNumberOfLots();
            }
        } else {
            if (position.isLong()) {
                return (position.getSecurity().getCloses()[position.getSecurity().getCloses().length - 1] - position.getEntryPrice())  * position.getNumberOfLots();
            } else {
                return (position.getEntryPrice() - position.getSecurity().getCloses()[position.getSecurity().getCloses().length - 1])  * position.getNumberOfLots();
            }
        }
    }

    public static double getPositionCommission(Position position) {
        if (!position.isActive()) {
            return (position.getEntryCommission() + position.getExitCommission()) * position.getNumberOfLots();
        } else {
            return (position.getEntryCommission())  * position.getNumberOfLots();
        }
    }

    public static int barsHeld(Position position) {
        return position.getFinishBar() - position.getInitialBar();
    }

    public static double getTotalProfitWithCommission(List<Position> positions) {
        double profit = 0;
        double commission = 0;
        for (Position position : positions) {
            profit += getPositionProfitForLastBar(position);
            commission += getPositionCommission(position);
        }
        return profit - commission;
    }

    public static double getTotalCommission(List<Position> positions) {
        double commission = 0;
        for (Position position : positions) {
            commission += getPositionCommission(position);
        }
        return commission;

    }

    public static double getTotalProfitToAveragePrice(List<Position> positions) {
        double totalProfit = getTotalProfitWithCommission(positions);
        double averagePrice = MathUtils.getDoubleAverage(positions.get(0).getSecurity().getCloses());
        return totalProfit / averagePrice * 100;
    }

    public static double getBarProfit(List<Position> positions) {
        if (positions == null || positions.size() == 0) {
            return 0;
        }
        double totalProfit = getTotalProfitWithCommission(positions);
        return totalProfit / positions.get(0).getSecurity().getCloses().length;
    }

    /**
     * Расчет прибыли в годовом выражении в пункатах котировки
     * @param positions Список позиций
     * @return Прибыль в годовом выражении в пункатах котировки
     */
    public static double getYearProfit(List<Position> positions) {
        double totalProfit = getTotalProfitWithCommission(positions);
        if (positions.size() > 0) {
            String initialDate = String.valueOf(positions.get(0).getSecurity().getDates()[0]);
            String finishDate = String.valueOf(positions.get(0).getSecurity().getDates()[positions.get(0).getSecurity().barsCount() - 1]);
            double partOfYear = DateTimeUtils.getPartOfYear(initialDate, finishDate);
            return totalProfit / partOfYear;
        }
        return 0;
    }

    /**
     * Расчет прибыли в месячном выражении в пункатах котировки
     * @param positions Список позиций
     * @return Прибыль в годовом выражении в пункатах котировки
     */
    public static double getMonthProfit(List<Position> positions) {
        double totalProfit = getTotalProfitWithCommission(positions);
        if (positions.size() > 0) {
            String initialDate = String.valueOf(positions.get(0).getSecurity().getDates()[0]);
            String finishDate = String.valueOf(positions.get(0).getSecurity().getDates()[positions.get(0).getSecurity().barsCount() - 1]);
            double partOfMonth = DateTimeUtils.getPartOfMonth(initialDate, finishDate);
            return totalProfit / partOfMonth;
        }
        return 0;
    }

    public static double[] getMinAndMaxNonFixedFinResult(List<Position> positions, Security sec) {
        List<double[]> profitDynamic = PositionUtils.getMaxMinNoFixedAndRealResultsForBars(positions, sec);
//        for (double[] arr : profitDynamic) {
//            double[] newArr = new double[500];
//            for (int i = 0; i < 500; i++) {
//                newArr[i] = arr[i];
//            }
//            System.out.println(Arrays.toString(newArr));
//        }
        double maxValueOfNonFixedProfit = Arrays.stream(profitDynamic.get(0)).max().getAsDouble();
        double totalProfitWithoutCommission = profitDynamic.get(1)[profitDynamic.get(1).length - 1];
        double minValueOfNonFixedProfit = Arrays.stream(profitDynamic.get(1)).min().getAsDouble();
        return new double[] {maxValueOfNonFixedProfit, totalProfitWithoutCommission, minValueOfNonFixedProfit};
    }


    public static double getMfe(List<Position> positions) {
        double generalMfe = 0;
        for (Position position : positions) {
            generalMfe += position.calculateMfe();
        }
        return generalMfe;
    }

    public static double getMae(List<Position> positions) {
        double generalMae = 0;
        for (Position position : positions) {
            generalMae += position.calculateMae();
        }
        return generalMae;
    }

    public static double getMaxDrawdown(List<Position> positions) {
        double generalResult = 0;
        double currentDrawdown = 0;
        double maxDrawdown = 0;
        double currentFixedDrawdown = 0;
        double maxFixedDrawdown = 0;

        double currentMaxValue = 0;

        for (int i = 0; i < positions.size() - 1; i++) {
            double posResult = !positions.get(i).isActive() ? positions.get(i).getPositionProfitWithoutCommissionForLastBar() -
                    positions.get(i).getEntryCommission() - positions.get(i).getExitCommission() :
                    positions.get(i).getPositionProfitWithoutCommissionForLastBar() - positions.get(i).getEntryCommission();
            generalResult += posResult;
            if (currentMaxValue < generalResult) {
                currentMaxValue = generalResult;
            }
            currentDrawdown = generalResult - currentMaxValue + positions.get(i + 1).calculateMae();

            if (currentDrawdown < maxDrawdown) {
                maxDrawdown = currentDrawdown;
//                System.out.println(generalResult + " " + currentMaxValue + " " + positions.get(i + 1).calculateMae());
            }
            currentFixedDrawdown = generalResult - currentMaxValue;
            if (currentFixedDrawdown < maxFixedDrawdown) {
                maxFixedDrawdown = currentFixedDrawdown;
            }
        }
        return maxDrawdown - positions.get(0).getExitCommission();

    }

}
