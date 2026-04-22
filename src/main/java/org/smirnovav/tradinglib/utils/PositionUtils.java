package org.smirnovav.tradinglib.utils;

import org.smirnovav.tradinglib.securities.Position;
import org.smirnovav.tradinglib.securities.Security;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PositionUtils {

    private PositionUtils() {
    }



    public static List<double[]> getMaxMinNoFixedAndRealResultsForBars(List<Position> positions, Security sec) {
        int[] startFinishBars = getRealStartAndFinishBars(positions);
        int startBar = startFinishBars[0];
        int finishBar = startFinishBars[1];
        double[] minResults = new double[sec.barsCount()];
        double[] resultsAtClose = new double[sec.barsCount()];
        double[] maxResults = new double[sec.barsCount()];
        for (int i = 0; i < sec.barsCount(); i++) {
            double minResultForBar = 0;
            double resultAtCloseForBar = 0;
            double maxResultForBar = 0;
            if (i < startBar) {
                minResults[i] = 0;
                resultsAtClose[i] = 0;
                maxResults[i] = 0;
            } else if (i > finishBar) {
                for (Position position : positions) {
                    double profitForClose = position.profitForCloseOfBarWithCommission(i);
                    resultAtCloseForBar += profitForClose;
                    maxResultForBar += profitForClose;
                    minResultForBar += profitForClose;
                }
            }
            else {
                for (Position position : positions) {
                    resultAtCloseForBar += position.profitForCloseOfBarWithCommission(i);
                    double[] extremeResults = position.maxAndMinNonFixedProfitBarWithCommission(i);
                    maxResultForBar += extremeResults[0];
                    minResultForBar += extremeResults[1];
                }
            }
            minResults[i] = minResultForBar;
            resultsAtClose[i] = resultAtCloseForBar;
            maxResults[i] = maxResultForBar;
        }
        return List.of(maxResults, resultsAtClose, minResults);
    }

    public static int[] getRealStartAndFinishBars(List<Position> positions) {
        if (positions.size() > 0) {
            List<Integer> startPositionsBars = new ArrayList<>();
            List<Integer> finishPositionsBars = new ArrayList<>();
            boolean isActivePosition = false;
            for (Position position : positions) {
                startPositionsBars.add(position.getInitialBar());
                finishPositionsBars.add(position.getFinishBar());
                if (position.isActive())
                    isActivePosition = true;
            }
            int minStart = Collections.min(startPositionsBars);
            int maxFinish;
            if (isActivePosition) {
                maxFinish = positions.get(0).getSecurity().barsCount() - 1;
            } else {
                maxFinish = Collections.max(finishPositionsBars);
            }
            return new int[] {minStart, maxFinish};
        }
        return new int[] {0, 0};
    }

}
