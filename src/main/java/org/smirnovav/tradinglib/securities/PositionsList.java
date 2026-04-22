package org.smirnovav.tradinglib.securities;

import org.smirnovav.tradinglib.utils.Formatters;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class PositionsList {

    List<Position> positions = new LinkedList<>();



    public List<Position> getAllPositions() {
        return positions;
    }

    public void addNewPosition(Position position) {
        positions.add(position);
    }

    public Position getLastActiveForSignal(String entrySignalName) {
        Position position = null;
        for (Position currentPos : positions) {
            if (currentPos.isActive() && currentPos.getInitialSignalName().equals(entrySignalName)) {
                position = currentPos;
            }
        }
        return position;
    }

    /**
     * Находит последнюю позицию (активную или неактивную) до определенного номера бара котировки
     * @param barNumber Номер бара до которого ищется последняя позиция
     * @return последнюю позицию (активную или неактивную) до определенного номера бара котировки
     */
    public Position getLastPosition(int barNumber) {
        if (positions.size() == 0) {
            return null;
        }
        List<Position> positionsBeforeBarNum = new ArrayList<>();
        for (Position position : positions) {
            if (position.getInitialBar() <= barNumber) {
                positionsBeforeBarNum.add(position);
            }
        }
        if (positionsBeforeBarNum.size() == 0) {
            return null;
        } else {
            return positionsBeforeBarNum.get(positionsBeforeBarNum.size() - 1);
        }
    }

    //Расчет количества прибыльных и убыточных сделок подряд для всех позиций, только для лонговых, только для шортовых

    public int getProfitableDealsInRow() {
        int counter = 0;
        int profitDealsInRow = 0;
        for (Position position : positions) {
            if (position.isProfitable()) {
                counter++;
            } else {
                if (counter > profitDealsInRow) {
                    profitDealsInRow = counter;
                }
                counter = 0;
            }
        }
        return profitDealsInRow;
    }
    public int getProfitableLongDealsInRow() {
        int counter = 0;
        int longProfitDealsInRow = 0;
        for (Position position : positions) {
            if (position.isLong()) {
                if (position.isProfitable()) {
                    counter++;
                } else {
                    if (counter > longProfitDealsInRow) {
                        longProfitDealsInRow = counter;
                    }
                    counter = 0;
                }
            }
        }
        return longProfitDealsInRow;
    }
    public int getProfitableShortDealsInRow() {
        int counter = 0;
        int shortProfitDealsInRow = 0;
        for (Position position : positions) {
            if (!position.isLong()) {
                if (position.isProfitable()) {
                    counter++;
                } else {
                    if (counter > shortProfitDealsInRow) {
                        shortProfitDealsInRow = counter;
                    }
                    counter = 0;
                }
            }
        }
        return shortProfitDealsInRow;
    }
    public int getUnprofitableDealsInRow() {
        int counter = 0;
        int lossDealsInRow = 0;
        for (Position position : positions) {
            if (!position.isProfitable()) {
                counter++;
            } else {
                if (counter > lossDealsInRow) {
                    lossDealsInRow = counter;
                }
                counter = 0;
            }
        }
        return lossDealsInRow;
    }
    public int getUnprofitableLongDealsInRow() {
        int counter = 0;
        int longLossDealsInRow = 0;
        for (Position position : positions) {
            if (position.isLong()) {
                if (!position.isProfitable()) {
                    counter++;
                } else {
                    if (counter > longLossDealsInRow) {
                        longLossDealsInRow = counter;
                    }
                    counter = 0;
                }
            }
        }
        return longLossDealsInRow;
    }
    public int getUnprofitableShortDealsInRow() {
        int counter = 0;
        int shortLossDealsInRow = 0;
        for (Position position : positions) {
            if (!position.isLong()) {
                if (!position.isProfitable()) {
                    counter++;
                } else {
                    if (counter > shortLossDealsInRow) {
                        shortLossDealsInRow = counter;
                    }
                    counter = 0;
                }
            }
        }
        return shortLossDealsInRow;
    }




    // Вывод длинных и коротких, прибыльных и убыточных позиций

    public List<Position> getProfitablePositions() {
        List<Position> profitablePositions = new ArrayList<>();
        for (Position position : positions) {
            if (position.isProfitable()) {
                profitablePositions.add(position);
            }
        }
        return profitablePositions;
    }

    public List<Position> getUnprofitablePositions() {
        List<Position> unprofitablePositions = new ArrayList<>();
        for (Position position : positions) {
            if (!position.isProfitable()) {
                unprofitablePositions.add(position);
            }
        }
        return unprofitablePositions;
    }

    public List<Position> getLongPositions() {
        List<Position> longPositions = new ArrayList<>();
        for (Position position : positions) {
            if (position.isLong()) {
                longPositions.add(position);
            }
        }
        return longPositions;
    }

    public List<Position> getShortPositions() {
        List<Position> shortPositions = new ArrayList<>();
        for (Position position : positions) {
            if (!position.isLong()) {
                shortPositions.add(position);
            }
        }
        return shortPositions;
    }

    public List<Position> getLongProfitablePositions() {
        List<Position> longProfitablePositions = new ArrayList<>();
        for (Position position : positions) {
            if (position.isLong() && position.isProfitable()) {
                longProfitablePositions.add(position);
            }
        }
        return longProfitablePositions;
    }

    public List<Position> getLongUnprofitablePositions() {
        List<Position> longUnprofitablePositions = new ArrayList<>();
        for (Position position : positions) {
            if (position.isLong() && !position.isProfitable()) {
                longUnprofitablePositions.add(position);
            }
        }
        return longUnprofitablePositions;
    }

    public List<Position> getShortProfitablePositions() {
        List<Position> longProfitablePositions = new ArrayList<>();
        for (Position position : positions) {
            if (!position.isLong() && position.isProfitable()) {
                longProfitablePositions.add(position);
            }
        }
        return longProfitablePositions;
    }

    public List<Position> getShortUnprofitablePositions() {
        List<Position> longUnprofitablePositions = new ArrayList<>();
        for (Position position : positions) {
            if (!position.isLong() && !position.isProfitable()) {
                longUnprofitablePositions.add(position);
            }
        }
        return longUnprofitablePositions;
    }



    // Расчет MFE, average MFE%, MAE, average MAE%

    public double getGeneralMfe() {
        double generalMfe = 0;
        for (Position position : positions) {
            generalMfe += position.calculateMfe();
        }
        return generalMfe;
    }

    public double getGeneralMae() {
        double generalMae = 0;
        for (Position position : positions) {
            generalMae += position.calculateMae();
        }
        return generalMae;
    }

    public double getAverageGeneralMfePrc() {
        double generalMfePrcSum = 0;
        for (Position position : positions) {
            generalMfePrcSum += position.calculateMfePrc();
        }
        return generalMfePrcSum / positions.size();
    }

    public double getAverageGeneralMaePrc() {
        double generalMaePrcSum = 0;
        for (Position position : positions) {
            generalMaePrcSum += position.calculateMaePrc();
        }
        return generalMaePrcSum / positions.size();
    }

    protected void cleanPositions() {
        positions = new ArrayList<>();
    }



    // Вывод данных

    public String getDealsLog() {
        double tempResult = 0;
        String header = ";Позиция;Символ;Лоты;Изменение/Максимум Лотов;Исполнение входа;Сигнал входа;Бар входа;Дата входа;" +
                "Время входа;Цена входа;Комиссия входа;Исполнение выхода;Сигнал выхода;Бар выхода;Дата выхода;Время выхода;" +
                "Цена выхода;Комиссия выхода;Средневзвешенная цена входа;П/У;П/У сделки;П/У с одного лота;" +
                "Зафиксированная П/У;Открытая П/У;Продолж. (баров);Доход/Бар;Общий П/У;% изменения;MAE;MAE %;MFE;MFE %" + "\n";
        StringBuilder builder = new StringBuilder();
        builder.append(header);
        for (Position position : positions) {
            String[] parts = position.getDealsLogLine();
            String part1 = parts[0];
            String part2 = parts[1];
            tempResult += position.getPositionProfitWithoutCommissionForLastBar() - position.getEntryCommission();
            tempResult += !position.isActive() ? - position.getExitCommission() : 0;
            String line = part1 + Formatters.getDealsLogNumber(tempResult, positions.get(0).getSecurity().getToolInfo().getNumbersAfterPoint()) + part2;
            builder.append(line);
        }
        return builder.toString();
    }

    public void dealsLogToCsvFile(String filePath) {
        String result = getDealsLog();
        try (FileWriter writer = new FileWriter(filePath, Charset.forName("cp1251"))) {
            writer.write(result);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


}
