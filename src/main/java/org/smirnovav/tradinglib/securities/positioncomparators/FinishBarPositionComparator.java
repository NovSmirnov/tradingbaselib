package org.smirnovav.tradinglib.securities.positioncomparators;

import org.smirnovav.tradinglib.securities.Position;

import java.util.Comparator;

public class FinishBarPositionComparator implements Comparator<Position> {
    @Override
    public int compare(Position position1, Position position2) {
        return Integer.compare(position1.getFinishBar(), position2.getFinishBar());
    }
}
