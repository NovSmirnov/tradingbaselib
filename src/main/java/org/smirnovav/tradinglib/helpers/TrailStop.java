package org.smirnovav.tradinglib.helpers;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.smirnovav.tradinglib.securities.Position;

@AllArgsConstructor
@Getter
public class TrailStop {
    private double stopLoss;
    private double trailEnable;
    private double trailLoss;

    /**
     * Расчитывает уровень стопа для текущей позиции на номере бара котировки, используя трейл стоп
     * @param position Обсчитываемая позиция
     * @param barNum Номер бара котировки
     * @return Уровень стопа для текущей позиции на номере бара котировки, используя трейл стоп
     */
    public double execute(Position position, int barNum) {
        if (position.isLong()) {
            double maxLevel = position.getAverageEntryPrice();
            for (int i = position.getInitialBar(); i <= barNum; i++) {
                if (position.getSecurity().getHighs()[i] > maxLevel) {
                    maxLevel = position.getSecurity().getHighs()[i];
                }
            }
            if (maxLevel > position.getAverageEntryPrice() * (1 + (trailEnable / 100))) {
                return maxLevel * (1 - (trailLoss / 100));
            } else {
                return position.getAverageEntryPrice() * (1 - (stopLoss / 100));
            }
        } else {
            double minLevel = position.getAverageEntryPrice();
            for (int i = position.getInitialBar(); i <= barNum; i++) {
                if (position.getSecurity().getLows()[i] < minLevel) {
                    minLevel = position.getSecurity().getLows()[i];
                }
            }
            if (minLevel < position.getAverageEntryPrice() * (1 - (trailEnable / 100))) {
                return minLevel * (1 + (trailLoss / 100));
            } else {
                return position.getAverageEntryPrice() * (1 + (stopLoss / 100));
            }
        }
    }
}
