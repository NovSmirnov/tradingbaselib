package org.smirnovav.tradinglib.securities;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.smirnovav.tradinglib.utils.DateTimeUtils;
import org.smirnovav.tradinglib.utils.FinancialUtils;
import org.smirnovav.tradinglib.utils.Formatters;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Calendar;

@Builder
@Getter
@ToString
public class Position {
    private int initialBar;
    private int finishBar;
    private boolean isActive;
    private boolean isLong;
    private double entryPrice;
    private double averageEntryPrice;
    private double closePrice;
    private String initialSignalName;
    private String closeSignalName;
    private int numberOfLots;
    private double entryCommission;
    private double exitCommission;
    private Security security;

    //TODO Переписать методы для расчета результатов по позиции исходя из появления поля averageEntryPrice

    public void closeAtPrice(int barNum, double price, String closeSignalName) {
        finishBar = barNum;
        isActive = false;
        closePrice = price;
        exitCommission = security.getToolInfo().getCommissionInQuoteUnits();
        this.closeSignalName = closeSignalName;
    }

    public void closeAtMarket(int barNum, String closeSignalName) {
        finishBar = barNum;
        isActive = false;
        closePrice = security.getQuote().getOpen()[barNum];
        exitCommission = security.getToolInfo().getCommissionInQuoteUnits();
        this.closeSignalName = closeSignalName;
    }

    public void closeAtStop(int barNum, double stopLoss, String closeSignalName) {
        double realStopLoss = roundPrice(stopLoss);
        if (isLong) {
            if (security.getQuote().getLow()[barNum] <= realStopLoss) {
                if (security.getQuote().getOpen()[barNum] <= realStopLoss) {
                    closePrice = security.getQuote().getOpen()[barNum];
                } else {
                    closePrice = realStopLoss;
                }
                finishBar = barNum;
                isActive = false;
                exitCommission = security.getToolInfo().getCommissionInQuoteUnits();
                this.closeSignalName = closeSignalName;
            }
        } else {
            if (security.getQuote().getHigh()[barNum] >= realStopLoss) {
                if (security.getQuote().getOpen()[barNum] >= realStopLoss) {
                    closePrice = security.getQuote().getOpen()[barNum];
                } else {
                    closePrice = realStopLoss;
                }
                finishBar = barNum;
                isActive = false;
                exitCommission = security.getToolInfo().getCommissionInQuoteUnits();
                this.closeSignalName = closeSignalName;
            }
        }
    }

    public void closeAtProfit(int barNum, double takeProfit, String closeSignalName) {
        double realTakeProfit = roundPrice(takeProfit);
        if (isLong) {
            if (security.getQuote().getHigh()[barNum] >= realTakeProfit) {
                if (security.getQuote().getOpen()[barNum] >= realTakeProfit) {
                    closePrice = security.getQuote().getOpen()[barNum];
                } else {
                    closePrice = realTakeProfit;
                }
                finishBar = barNum;
                isActive = false;
                exitCommission = security.getToolInfo().getCommissionInQuoteUnits();
                this.closeSignalName = closeSignalName;
            }
        } else {
            if (security.getQuote().getLow()[barNum] <= realTakeProfit) {
                if (security.getQuote().getOpen()[barNum] <= realTakeProfit) {
                    closePrice = security.getQuote().getOpen()[barNum];
                } else {
                    closePrice = realTakeProfit;
                }
                finishBar = barNum;
                isActive = false;
                exitCommission = security.getToolInfo().getCommissionInQuoteUnits();
                this.closeSignalName = closeSignalName;
            }
        }
    }

    public double profitForCloseOfBarWithCommission(int barNum) {
        if (barNum <= initialBar) {
            return 0;
        } else if (barNum >= finishBar){
            return FinancialUtils.getPositionProfitForLastBar(this) - entryCommission - exitCommission;
        } else {
            if (isLong) {
                return (security.getCloses()[barNum] - averageEntryPrice) * numberOfLots - entryCommission;
            } else {
                return (averageEntryPrice - security.getCloses()[barNum])  * numberOfLots - exitCommission;
            }
        }
    }

    /**
     * Рассчитывает для позиции (если она активна) наибольшую и наименьшую величину незафиксированной прибыли для текущего бара
     * Это необходимо для дальнейшего рассчета максимальной просадки и максимальной величины незафиксированной прибыли
     * @param barNum Номер текущего бара
     * @return Массив из максимальной и минимальной незафиксированной прибыли на определенном баре для данной позиции
     */
    public double[] maxAndMinNonFixedProfitBarWithCommission(int barNum) {
        if (barNum <= initialBar) {
            return new double[] {0, 0};
        } else if (barNum >= finishBar){
            double result = FinancialUtils.getPositionProfitForLastBar(this) - entryCommission - exitCommission;
            return new double[] {result, result};
        } else {
            double maxValue;
            double minValue;
            if (isLong) {
                maxValue = (security.getHighs()[barNum] -averageEntryPrice) * numberOfLots - entryCommission;
                minValue = (security.getLows()[barNum] - averageEntryPrice) * numberOfLots - entryCommission;
            } else {
                maxValue = (averageEntryPrice - security.getLows()[barNum]) * numberOfLots - entryCommission;
                minValue = (averageEntryPrice - security.getHighs()[barNum]) * numberOfLots - entryCommission;
            }
            return new double[] {maxValue, minValue};
        }
    }

    public boolean isProfitable() {
        if (!isActive) {
            return (getPositionProfitWithoutCommissionForLastBar() - entryCommission - exitCommission) > 0;
        } else {
            return (getPositionProfitWithoutCommissionForLastBar() - entryCommission) > 0;
        }
    }

    public double getPositionProfitWithoutCommissionForLastBar() {
        if (!isActive) {
            if (isLong) {
                return (closePrice - averageEntryPrice) * numberOfLots;
            } else {
                return (averageEntryPrice - closePrice)  * numberOfLots;
            }
        } else {
            if (isLong) {
                return (security.getCloses()[security.getCloses().length - 1] - averageEntryPrice)  * numberOfLots;
            } else {
                return (averageEntryPrice - security.getCloses()[security.getCloses().length - 1])  * numberOfLots;
            }
        }
    }

    public double getPositionProfitWithCommissionForLastBar() {
        if (!isActive) {
            if (isLong) {
                return ((closePrice - averageEntryPrice) * numberOfLots) - (entryCommission * numberOfLots) - (exitCommission * numberOfLots);
            } else {
                return (averageEntryPrice - closePrice)  * numberOfLots - (entryCommission * numberOfLots) - (exitCommission * numberOfLots);
            }
        } else {
            if (isLong) {
                return ((security.getCloses()[security.getCloses().length - 1] - averageEntryPrice)  * numberOfLots) - (entryCommission * numberOfLots);
            } else {
                return ((averageEntryPrice - security.getCloses()[security.getCloses().length - 1])  * numberOfLots)  - (entryCommission * numberOfLots);
            }
        }
    }

    public double getCommission() {
        if (isActive) {
            return entryCommission;
        } else {
            return entryCommission + exitCommission;
        }
    }

    public int barsHeld() {
        if (!isActive) {
            return finishBar - initialBar;
        } else {
            return security.barsCount() - 1 - initialBar;
        }
    }

    public double calculateMfe(){
        double mfe;
        double highPrice = averageEntryPrice;
        double lowPrice = averageEntryPrice;
        if (!isActive) {
            if (isLong) {
                if (isProfitable()) {
                    mfe = closePrice - averageEntryPrice;
                } else {
                    for (int i = initialBar; i <= finishBar; i++) {
                        if (security.getHighs()[i] > highPrice) {
                            highPrice = security.getHighs()[i];
                        }
                    }
                    mfe = highPrice - averageEntryPrice;
                }
            } else {
                if (isProfitable()) {
                    mfe = averageEntryPrice - closePrice;
                } else {
                    for (int i = initialBar; i <= finishBar; i++) {
                        if (security.getLows()[i] < lowPrice) {
                            lowPrice = security.getLows()[i];
                        }
                    }
                    mfe = averageEntryPrice - lowPrice;
                }
            }
        } else {
            if (isLong) {
                if (isProfitable()) {
                    mfe = getPositionProfitWithoutCommissionForLastBar();
                } else {
                    for (int i = initialBar; i < security.barsCount(); i++) {
                        if (security.getHighs()[i] > highPrice) {
                            highPrice = security.getHighs()[i];
                        }
                    }
                    mfe = highPrice - averageEntryPrice;
                }
            } else {
                if (isProfitable()) {
                    mfe = getPositionProfitWithoutCommissionForLastBar();
                } else {
                    for (int i = initialBar; i < security.barsCount(); i++) {
                        if (security.getLows()[i] < lowPrice) {
                            lowPrice = security.getLows()[i];
                        }
                    }
                    mfe = averageEntryPrice - lowPrice;
                }
            }
        }
        return mfe;
    }

    public double calculateMfePrc(){
        double mfePrc;
        double highPrice = averageEntryPrice;
        double lowPrice = averageEntryPrice;
        if (!isActive) {
            if (isLong) {
                if (isProfitable()) {
                    mfePrc = (closePrice - averageEntryPrice) / averageEntryPrice * 100;
                } else {
                    for (int i = initialBar; i <= finishBar; i++) {
                        if (security.getHighs()[i] > highPrice) {
                            highPrice = security.getHighs()[i];
                        }
                    }
                    mfePrc = (highPrice - averageEntryPrice) / averageEntryPrice * 100;
                }
            } else {
                if (isProfitable()) {
                    mfePrc = (averageEntryPrice - closePrice) / averageEntryPrice * 100;
                } else {
                    for (int i = initialBar; i <= finishBar; i++) {
                        if (security.getLows()[i] < lowPrice) {
                            lowPrice = security.getLows()[i];
                        }
                    }
                    mfePrc = (averageEntryPrice - lowPrice) / averageEntryPrice * 100;
                }
            }
        } else {
            if (isLong) {
                if (isProfitable()) {
                    mfePrc = getPositionProfitWithoutCommissionForLastBar() / averageEntryPrice * 100;
                } else {
                    for (int i = initialBar; i < security.barsCount(); i++) {
                        if (security.getHighs()[i] > highPrice) {
                            highPrice = security.getHighs()[i];
                        }
                    }
                    mfePrc = (highPrice - averageEntryPrice) / averageEntryPrice * 100;
                }
            } else {
                if (isProfitable()) {
                    mfePrc = getPositionProfitWithoutCommissionForLastBar() / averageEntryPrice * 100;
                } else {
                    for (int i = initialBar; i < security.barsCount(); i++) {
                        if (security.getLows()[i] < lowPrice) {
                            lowPrice = security.getLows()[i];
                        }
                    }
                    mfePrc = (averageEntryPrice - lowPrice) / averageEntryPrice * 100;
                }
            }
        }
        return mfePrc;
    }

    public int calculateMfeBar() {
        int mfeBar = 0;
        double highPrice = averageEntryPrice;
        double lowPrice = averageEntryPrice;
        if (!isActive) {
            if (isLong) {
                for (int i = initialBar; i <= finishBar; i++) {
                    if (security.getHighs()[i] > highPrice) {
                        mfeBar = i;
                    }
                }
            } else {
                for (int i = initialBar; i <= finishBar; i++) {
                    if (security.getLows()[i] < lowPrice) {
                        mfeBar = i;
                    }
                }
            }

        } else {
            if (isLong) {
                for (int i = initialBar; i < security.barsCount(); i++) {
                    if (security.getHighs()[i] > highPrice) {
                        mfeBar = i;
                    }
                }
            } else {
                for (int i = initialBar; i < security.barsCount(); i++) {
                    if (security.getLows()[i] < lowPrice) {
                        mfeBar = i;
                    }
                }
            }
        }
        return mfeBar;
    }

    public double calculateMae(){
        double mae;
        double highPrice = averageEntryPrice;
        double lowPrice = averageEntryPrice;
        if (!isActive) {
            if (isLong) {
                if (isProfitable()) {
                    for (int i = initialBar; i <= finishBar; i++) {
                        if (security.getLows()[i] < lowPrice) {
                            lowPrice = security.getLows()[i];
                        }
                    }
                    mae = lowPrice - averageEntryPrice;
                } else {
                    mae = closePrice - averageEntryPrice;
                }
            } else {
                if (isProfitable()) {
                    for (int i = initialBar; i <= finishBar; i++) {
                        if (security.getHighs()[i] > highPrice) {
                            highPrice = security.getHighs()[i];
                        }
                    }
                    mae = averageEntryPrice - highPrice;
                } else {
                    mae = averageEntryPrice - closePrice;
                }
            }
        } else {
            if (isLong) {
                if (isProfitable()) {
                    for (int i = initialBar; i < security.barsCount(); i++) {
                        if (security.getLows()[i] < lowPrice) {
                            lowPrice = security.getLows()[i];
                        }
                    }
                    mae = lowPrice - averageEntryPrice;
                } else {
                    mae = getPositionProfitWithoutCommissionForLastBar();
                }
            } else {
                if (isProfitable()) {
                    for (int i = initialBar; i < security.barsCount(); i++) {
                        if (security.getHighs()[i] > highPrice) {
                            highPrice = security.getHighs()[i];
                        }
                    }
                    mae = averageEntryPrice - highPrice;
                } else {
                    mae = getPositionProfitWithoutCommissionForLastBar();
                }
            }

        }
        return mae;
    }

    public double calculateMaePrc(){
        double maePrc;
        double highPrice = averageEntryPrice;
        double lowPrice = averageEntryPrice;
        if (!isActive) {
            if (isLong) {
                if (isProfitable()) {
                    for (int i = initialBar; i <= finishBar; i++) {
                        if (security.getLows()[i] < lowPrice) {
                            lowPrice = security.getLows()[i];
                        }
                    }
                    maePrc = (lowPrice - averageEntryPrice) / averageEntryPrice * 100;
                } else {
                    maePrc = (closePrice - averageEntryPrice) / averageEntryPrice * 100;
                }

            } else {
                if (isProfitable()) {
                    for (int i = initialBar; i <= finishBar; i++) {
                        if (security.getHighs()[i] > highPrice) {
                            highPrice = security.getHighs()[i];
                        }
                    }
                    maePrc = (averageEntryPrice - highPrice) / averageEntryPrice * 100;

                } else {
                    maePrc = (averageEntryPrice - closePrice) / averageEntryPrice * 100;
                }
            }

        } else {
            if (isLong) {
                if (isProfitable()) {
                    for (int i = initialBar; i < security.barsCount(); i++) {
                        if (security.getLows()[i] < lowPrice) {
                            lowPrice = security.getLows()[i];
                        }
                    }
                    maePrc = (lowPrice - averageEntryPrice) / averageEntryPrice * 100;
                } else {
                    maePrc = getPositionProfitWithoutCommissionForLastBar() / averageEntryPrice * 100;
                }
            } else {
                if (isProfitable()) {
                    for (int i = initialBar; i < security.barsCount(); i++) {
                        if (security.getHighs()[i] > highPrice) {
                            highPrice = security.getHighs()[i];
                        }
                    }
                    maePrc = (entryPrice - highPrice) / averageEntryPrice * 100;

                } else {
                    maePrc = getPositionProfitWithoutCommissionForLastBar() / averageEntryPrice * 100;
                }
            }
        }
        return maePrc;
    }

    public int calculateMaeBar() {
        int maeBar = 0;
        double highPrice = averageEntryPrice;
        double lowPrice = averageEntryPrice;
        if (!isActive) {
            if (isLong) {
                for (int i = initialBar; i <= finishBar; i++) {
                    if (security.getLows()[i] < lowPrice) {
                        maeBar = i;
                    }
                }
            } else {
                for (int i = initialBar; i <= finishBar; i++) {
                    if (security.getHighs()[i] < highPrice) {
                        maeBar = i;
                    }
                }
            }
        } else {
            if (isLong) {
                for (int i = initialBar; i < security.barsCount(); i++) {
                    if (security.getLows()[i] < lowPrice) {
                        maeBar = i;
                    }
                }
            } else {
                for (int i = initialBar; i < security.barsCount(); i++) {
                    if (security.getHighs()[i] < highPrice) {
                        maeBar = i;
                    }
                }
            }

        }
        return maeBar;
    }

    public int calculateMaePrcBar(){
        int maePrcBar = 0;
        double highPrice = averageEntryPrice;
        double lowPrice = averageEntryPrice;
        if (!isActive) {
            if (isLong) {
                for (int i = initialBar; i <= finishBar; i++) {
                    if (security.getLows()[i] < lowPrice) {
                        maePrcBar = i;
                    }
                }
            } else {
                for (int i = initialBar; i <= finishBar; i++) {
                    if (security.getHighs()[i] < highPrice) {
                        maePrcBar = i;
                    }
                }
            }

        } else {
            if (isLong) {
                for (int i = initialBar; i < security.barsCount(); i++) {
                    if (security.getLows()[i] < lowPrice) {
                        maePrcBar = i;
                    }
                }
            } else {
                for (int i = initialBar; i < security.barsCount(); i++) {
                    if (security.getHighs()[i] < highPrice) {
                        maePrcBar = i;
                    }
                }
            }
        }
        return maePrcBar;
    }


    /**
     * Создает 2 части строки журнала сделок, разделение происходит для того, чтобы далее расчитывалась и вставлялась в журнал колонка накопленного результата
     * @return 2 части строки журнала сделок, разделение происходит для того, чтобы далее расчитывалась и вставлялась в журнал колонка накопленного результата
     */
    public String[] getDealsLogLine() {
        String header = ";Позиция;Символ;Лоты;Изменение/Максимум Лотов;Исполнение входа;Сигнал входа;Бар входа;Дата входа;" +
                "Время входа;Цена входа;Комиссия входа;Исполнение выхода;Сигнал выхода;Бар выхода;Дата выхода;Время выхода;" +
                "Цена выхода;Комиссия выхода;Средневзвешенная цена входа;П/У;П/У сделки;П/У с одного лота;" +
                "Зафиксированная П/У;Открытая П/У;Продолж. (баров);Доход/Бар;Общий П/У;% изменения;MAE;MAE %;MFE;MFE %";
        Calendar entryDateTime = DateTimeUtils.twoStringsToCalendar(String.valueOf(security.getDates()[initialBar]), security.getTimes()[initialBar]);
        Calendar exitDateTime = DateTimeUtils.twoStringsToCalendar(String.valueOf(security.getDates()[finishBar]), security.getTimes()[finishBar]);
        String longOrShort = isLong ? "Длинная" : "Короткая";
        String symbol = security.getTickers()[initialBar];
        String lots = isLong ? String.valueOf(numberOfLots) : "-" + String.valueOf(numberOfLots);
        String changeMaxOfLots = String.valueOf(numberOfLots);
        String entryExecution = "Обычное";
        String initialSignal = initialSignalName;
        String initialBarStr = String.valueOf(initialBar);
        String entryDate = DateFormatUtils.format(entryDateTime, "dd.MM.yyyy");
        String entryTime = DateFormatUtils.format(entryDateTime, "HH:mm:ss");
        String startPrice = Formatters.getDealsLogNumber(entryPrice, security.getToolInfo().getNumbersAfterPoint());
        String firstCommission =  Formatters.getDealsLogNumber(entryCommission, security.getToolInfo().getNumbersAfterPoint());
        String exitExecution = "Обычное";
        String exitSignal = closeSignalName;
        String finishBarStr = String.valueOf(finishBar);
        String exitDate = DateFormatUtils.format(exitDateTime, "dd.MM.yyyy");
        String exitTime = DateFormatUtils.format(exitDateTime, "HH:mm:ss");
        String finishPrice = Formatters.getDealsLogNumber(closePrice, security.getToolInfo().getNumbersAfterPoint());
        String secondCommission = Formatters.getDealsLogNumber(exitCommission, security.getToolInfo().getNumbersAfterPoint());
        //TODO Необходима переработка как класса так и всего рассчета для работы в плане добаления позиции по одному сигналу
        String averageEntryPriceStr = Formatters.getDealsLogNumber(averageEntryPrice, security.getToolInfo().getNumbersAfterPoint());
        String result = !isActive ? Formatters.getDealsLogNumber(getPositionProfitWithoutCommissionForLastBar() - entryCommission - exitCommission, security.getToolInfo().getNumbersAfterPoint()) :
                Formatters.getDealsLogNumber(getPositionProfitWithoutCommissionForLastBar() - entryCommission, security.getToolInfo().getNumbersAfterPoint()); // П/У
        String resultOfDeal = Formatters.getDealsLogNumber(getPositionProfitWithoutCommissionForLastBar(), security.getToolInfo().getNumbersAfterPoint());
        String resultPerLot = !isActive ? Formatters.getDealsLogNumber((getPositionProfitWithoutCommissionForLastBar() - entryCommission - exitCommission) / numberOfLots, security.getToolInfo().getNumbersAfterPoint()) :
                Formatters.getDealsLogNumber((getPositionProfitWithoutCommissionForLastBar() - entryCommission) / numberOfLots, security.getToolInfo().getNumbersAfterPoint());
        String fixedResult = !isActive ? Formatters.getDealsLogNumber(getPositionProfitWithoutCommissionForLastBar() - entryCommission - exitCommission, security.getToolInfo().getNumbersAfterPoint()) : "0";
        String nonFixedResult = isActive ? Formatters.getDealsLogNumber(getPositionProfitWithoutCommissionForLastBar() - entryCommission, security.getToolInfo().getNumbersAfterPoint()) : "0";
        String activeOrNot = isActive ? "1" : "0";
        String barsHeldStr = String.valueOf(barsHeld());
        String resultPerBar = Formatters.getDealsLogNumber((getPositionProfitWithoutCommissionForLastBar() - entryCommission - exitCommission) / barsHeld(), security.getToolInfo().getNumbersAfterPoint());


        String changePrc = Formatters.getDealsLogNumber((Double.parseDouble(result) / averageEntryPrice) * 100, 2);
        String mae = Formatters.getDealsLogNumber(calculateMae(),  security.getToolInfo().getNumbersAfterPoint());
        String maePrc = Formatters.getDealsLogNumber(calculateMaePrc(), 2);
        String mfe = Formatters.getDealsLogNumber(calculateMfe(), security.getToolInfo().getNumbersAfterPoint());
        String mfePrc = Formatters.getDealsLogNumber(calculateMfePrc(), 2);


        String part1 = "-;" + longOrShort + ";" + symbol + ";" + lots + ";" + changeMaxOfLots + ";" + entryExecution + ";" +
                initialSignal + ";" + initialBarStr + ";" + entryDate + ";" + entryTime + ";" + startPrice + ";" +
                firstCommission + ";" + exitExecution + ";" + exitSignal + ";" + finishBarStr + ";" + exitDate + ";" +
                exitTime + ";" + finishPrice + ";" + secondCommission + ";" + averageEntryPriceStr + ";" + result + ";" +
                resultOfDeal + ";" + resultPerLot + ";" + fixedResult + ";" + activeOrNot + ";" +
                barsHeldStr + ";" + resultPerBar + ";";
//        System.out.println(fixedResult + " " + nonFixedResult + " " + activeOrNot + " " + barsHeldStr);

        String part2 = ";" + changePrc + ";" + mae + ";" + maePrc + ";" + mfe + ";" + mfePrc + "\n";
        return new String[] {part1, part2};
    }

    public double roundPrice(double number) {
        int lastNumber;
        if (security.getToolInfo().getNumbersAfterPoint() <= 0) {
            String[] strings = String.valueOf(security.getToolInfo().getMinPriceStep()).split("\\.");
            char[] numberSymbols = strings[0].toCharArray();
            lastNumber = Integer.parseInt(String.valueOf(numberSymbols[numberSymbols.length - 1]));
        } else {
            char[] numberSymbols = String.valueOf(security.getToolInfo().getMinPriceStep()).toCharArray();
            lastNumber = Integer.parseInt(String.valueOf(numberSymbols[numberSymbols.length - 1]));
        }
        if (lastNumber == 1) {
            BigDecimal bigDecimal = new BigDecimal(number).setScale(security.getToolInfo().getNumbersAfterPoint(), RoundingMode.HALF_UP);
            return bigDecimal.doubleValue();
        } else {
            if (security.getToolInfo().getNumbersAfterPoint() <= 0) {
                int intNumber = (int) number;
                int offset = (int) (security.getToolInfo().getMinPriceStep());
                int o = intNumber % offset;
                int roundedNumber;
                if ((double) o / offset >= 0.5) {
                    roundedNumber = (int) (number + offset) / offset * offset;
                } else {
                    roundedNumber = (int) (number) / offset * offset;
                }
                return roundedNumber;
            } else {
                BigDecimal bigDecimal = new BigDecimal(number).setScale(security.getToolInfo().getNumbersAfterPoint() + 1, RoundingMode.HALF_UP);
                int multiplier = (int) Math.pow(10, security.getToolInfo().getNumbersAfterPoint() + 1);
//                System.out.println(multiplier);
                int intNumber = bigDecimal.multiply(new BigDecimal(multiplier)).intValue();
//                System.out.println(intNumber);
                int intOffset = (int) (security.getToolInfo().getMinPriceStep() * multiplier);
//                System.out.println(intOffset);
                int o = intNumber % intOffset;
//                System.out.println(o);
                int roundedNumber;
                if ((double) o / intOffset >= 0.5) {
                    roundedNumber = (int) (intNumber + intOffset) / intOffset * intOffset;
                } else {
                    roundedNumber = (int) (intNumber) / intOffset * intOffset;
                }
                BigDecimal result = new BigDecimal((double) roundedNumber / multiplier).setScale(security.getToolInfo().getNumbersAfterPoint(), RoundingMode.HALF_UP);
                return result.doubleValue();
            }
        }
    }

    public static double roundPriceAlt(double number, int numberAfterPoint, double minStep) {
        int lastNumber;
        if (numberAfterPoint <= 0) {
            String[] strings = String.valueOf(minStep).split("\\.");
            char[] numberSymbols = strings[0].toCharArray();
            lastNumber = Integer.parseInt(String.valueOf(numberSymbols[numberSymbols.length - 1]));
        } else {
            char[] numberSymbols = String.valueOf(minStep).toCharArray();
            lastNumber = Integer.parseInt(String.valueOf(numberSymbols[numberSymbols.length - 1]));
        }
        if (lastNumber == 1) {
            BigDecimal bigDecimal = new BigDecimal(number).setScale(numberAfterPoint, RoundingMode.HALF_UP);
            return bigDecimal.doubleValue();
        } else {
            if (numberAfterPoint <= 0) {
                int intNumber = (int) number;
                int offset = (int) (minStep);
                int o = intNumber % offset;
                int roundedNumber;
                if ((double) o / offset >= 0.5) {
                    roundedNumber = (int) (number + offset) / offset * offset;
                } else {
                    roundedNumber = (int) (number) / offset * offset;
                }
                return roundedNumber;
            } else {
                BigDecimal bigDecimal = new BigDecimal(number).setScale(numberAfterPoint + 1, RoundingMode.HALF_UP);
                int multiplier = (int) Math.pow(10, numberAfterPoint + 1);
                int intNumber = bigDecimal.multiply(new BigDecimal(multiplier)).intValue();
                int intOffset = (int) (minStep * multiplier);
                int o = intNumber % intOffset;
                int roundedNumber;
                if ((double) o / intOffset >= 0.5) {
                    roundedNumber = (int) (intNumber + intOffset) / intOffset * intOffset;
                } else {
                    roundedNumber = (int) (intNumber) / intOffset * intOffset;
                }
                BigDecimal result = new BigDecimal((double) roundedNumber / multiplier).setScale(numberAfterPoint, RoundingMode.HALF_UP);
                return result.doubleValue();
            }
        }
    }






}
