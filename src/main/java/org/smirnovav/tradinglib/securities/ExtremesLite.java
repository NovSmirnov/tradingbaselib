package org.smirnovav.tradinglib.securities;

import lombok.Getter;

import java.util.List;

@Getter
public class ExtremesLite {

    private double maxDrawdown;
    private double maxResult;
    public void execute(List<Position> positions) {
        double generalResult = 0;
        double currentDrawdown = 0;
        double currentMaxValue = 0;
        double currentNonFixedMaxValue = 0;

        for (int i = 0; i < positions.size() - 1; i++) {
            double posResult = !positions.get(i).isActive() ? positions.get(i).getPositionProfitWithoutCommissionForLastBar() -
                    positions.get(i).getEntryCommission() - positions.get(i).getExitCommission() :
                    positions.get(i).getPositionProfitWithoutCommissionForLastBar() - positions.get(i).getEntryCommission();
            generalResult += posResult;
            if (currentMaxValue < generalResult) {
                currentMaxValue = generalResult;
            }
            currentNonFixedMaxValue = generalResult + positions.get(i + 1).calculateMfe();
            if (currentNonFixedMaxValue > maxResult) {
                 maxResult = currentNonFixedMaxValue;
            }
            currentDrawdown = generalResult - currentMaxValue + positions.get(i + 1).calculateMae();
            if (currentDrawdown < maxDrawdown) {
                maxDrawdown = currentDrawdown;
            }
            if (i == positions.size() - 1) {
                posResult = !positions.get(i + 1).isActive() ? positions.get(i  +1).getPositionProfitWithoutCommissionForLastBar() -
                        positions.get(i + 1).getEntryCommission() - positions.get(i + 1).getExitCommission() :
                        positions.get(i  +1).getPositionProfitWithoutCommissionForLastBar() - positions.get(i + 1).getEntryCommission();
                generalResult += posResult;
                if (currentMaxValue < generalResult) {
                    currentMaxValue = generalResult;
                }
            }
        }
        maxDrawdown = maxDrawdown - positions.get(0).getExitCommission();

    }







}
