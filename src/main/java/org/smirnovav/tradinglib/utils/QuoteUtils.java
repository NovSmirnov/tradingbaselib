package org.smirnovav.tradinglib.utils;

import org.smirnovav.tradinglib.securities.Quote;

import java.util.*;

public class QuoteUtils {

    private QuoteUtils() {
    }

    /**
     * Сжимает в нужный таймфрейм котировку
     * @param quote Котировка, которую нужно сжать
     * @param timeFrame Значение целевого таймфрейма в целых числах от 2 до 60
     * @return Сжатую в нужный таймфрейм котировку
     */
    public static Quote compressorOut(Quote quote, int timeFrame) {
        SortedSet<Integer> datesList = new TreeSet<>();
        for (int i = 0; i < quote.getDate().length; i++) {
            datesList.add(quote.getDate()[i]);
        }
        Integer[] dates = datesList.toArray(new Integer[0]);
        String[][] times = minutesInDay();

        List<String> ticker = new ArrayList<>();
        List<Integer> timeframe = new ArrayList<>();
        List<Integer> date = new ArrayList<>();
        List<String> time = new ArrayList<>();
        List<Double> open = new ArrayList<>();
        List<Double> high = new ArrayList<>();
        List<Double> low = new ArrayList<>();
        List<Double> close = new ArrayList<>();
        List<Integer> volume = new ArrayList<>();

        if (timeFrame < 60) {
            int candleCounter = 0;
            int realTF = 60 % timeFrame == 0 ? 60 : 60 - timeFrame;
            for (int i : dates) {
                for (int j = 0; j < 24; j++) {
                    for (int n = 0; n < realTF; n += timeFrame) {
                        int vol = 0;
                        List<Double> highs = new ArrayList<>();
                        List<Double> lows = new ArrayList<>();
                        for (int s = 0; s < timeFrame; s++) {
                            if (i == quote.getDate()[candleCounter] && times[j][n + s].equals(quote.getTime()[candleCounter])) {
                                ticker.add(quote.getTicker()[candleCounter]);
                                timeframe.add(timeFrame);
                                date.add(i);
                                time.add(times[j][n]);
                                open.add(quote.getOpen()[candleCounter]);
                                if (s < timeFrame - 1) {
                                    for (int k = s; k < timeFrame; k++) {
                                        if (i == quote.getDate()[candleCounter] && times[j][n + k].equals(quote.getTime()[candleCounter])) {
                                            vol += quote.getVolume()[candleCounter];
                                            highs.add(quote.getHigh()[candleCounter]);
                                            lows.add((quote.getLow()[candleCounter]));
                                            if (candleCounter < quote.getOpen().length - 1) {
                                                candleCounter++;
                                            }
                                        }
                                    }
                                    volume.add(vol);
                                    high.add(Collections.max(highs));
                                    low.add(Collections.min(lows));
                                    close.add(quote.getClose()[candleCounter - 1]);
                                } else {
                                    high.add(quote.getHigh()[candleCounter]);
                                    low.add(quote.getLow()[candleCounter]);
                                    close.add(quote.getClose()[candleCounter]);
                                    volume.add(quote.getVolume()[candleCounter]);
                                    candleCounter++;
                                }
                                break;
                            }
                        }
                    }
                    //Часть кода, которая отрабатывает, если таймфрйм меньше часа и 60 не делится на него без остатка
                    if ((timeFrame < 60) && ((60 % timeFrame) != 0)) {
                        int n = 60 - (60 % timeFrame);
                        int vol = 0;
                        int tempTf = 60 % timeFrame;
                        List<Double> highs = new ArrayList<>();
                        List<Double> lows = new ArrayList<>();
                        for (int s = 0; s < tempTf; s++) {
                            if (i == quote.getDate()[candleCounter] && times[j][n + s].equals(quote.getTime()[candleCounter])) {
                                ticker.add(quote.getTicker()[candleCounter]);
                                timeframe.add(timeFrame);
                                date.add(i);
                                time.add(times[j][n]);
                                open.add(quote.getOpen()[candleCounter]);
                                if (s < tempTf - 1) {
                                    for (int k = s; k < tempTf; k++) {
                                        if (i == quote.getDate()[candleCounter] && times[j][n + k].equals(quote.getTime()[candleCounter])) {
                                            vol += quote.getVolume()[candleCounter];
                                            highs.add(quote.getHigh()[candleCounter]);
                                            lows.add((quote.getLow()[candleCounter]));
                                            if (candleCounter < quote.getOpen().length - 1) {
                                                candleCounter++;
                                            }
                                        }
                                    }
                                    volume.add(vol);
                                    high.add(Collections.max(highs));
                                    low.add(Collections.min(lows));
                                    close.add(quote.getClose()[candleCounter - 1]);
                                } else {
                                    high.add(quote.getHigh()[candleCounter]);
                                    low.add(quote.getLow()[candleCounter]);
                                    close.add(quote.getClose()[candleCounter]);
                                    volume.add(quote.getVolume()[candleCounter]);
                                    candleCounter++;
                                }
                                break;
                            }
                        }
                    }
                }
            }

        } else if (timeFrame == 60){
            int candleCounter = 0;
            for (int i : dates) {
                for (int j = 0; j < 24; j++) {
                    boolean firstEntry = true;
                    List<Double> highs = new ArrayList<>();
                    List<Double> lows = new ArrayList<>();
                    List<Double> closes = new ArrayList<>();
                    int vol = 0;
                    for (int n = 0; n < 60; n++) {
                        if (i == quote.getDate()[candleCounter] && times[j][n].equals(quote.getTime()[candleCounter])) {
                            if (firstEntry) {
                                ticker.add(quote.getTicker()[candleCounter]);
                                timeframe.add(timeFrame);
                                date.add(i);
                                time.add(quote.getTime()[candleCounter].substring(0, 2) + "0000");
                                open.add(quote.getOpen()[candleCounter]);
                                firstEntry = false;
                            }
                            highs.add(quote.getHigh()[candleCounter]);
                            lows.add(quote.getLow()[candleCounter]);
                            closes.add(quote.getClose()[candleCounter]);
                            vol += quote.getVolume()[candleCounter];
                            candleCounter++;
                            if (candleCounter == quote.getDate().length) {
                                break;
                            }
                        }
                    }
                    if (!firstEntry) {
                        high.add(Collections.max(highs));
                        low.add(Collections.min(lows));
                        close.add(closes.get(closes.size() - 1));
                        volume.add(vol);
                    }
                }
            }
        } else {
            System.out.println("Timeframe is incorrect!");
        }
        String[] newTicker = ticker.toArray(new String[0]);
        int[] newTimeframe = timeframe.stream().mapToInt(i -> i).toArray();
        int[] newDate = date.stream().mapToInt(i -> i).toArray();
        String[] newTime = time.toArray(new String[0]);
        double[] newOpen = open.stream().mapToDouble(i -> i).toArray();
        double[] newHigh = high.stream().mapToDouble(i -> i).toArray();
        double[] newLow = low.stream().mapToDouble(i -> i).toArray();
        double[] newClose = close.stream().mapToDouble(i -> i).toArray();
        int[] newVolume = volume.stream().mapToInt(i -> i).toArray();
        return Quote.builder()
                .ticker(newTicker)
                .timeframe(newTimeframe)
                .date(newDate)
                .time(newTime)
                .open(newOpen)
                .high(newHigh)
                .low(newLow)
                .close(newClose)
                .volume(newVolume)
                .build();
    }

    /**
     * Создаёт двумерный массив из всех 1440 минут в течение суток, записанных в формате "hhmmss"
     * @return Двумерный массив из всех 1440 минут в течение суток, записанных в формате "hhmmss"
     */
    private static String[][] minutesInDay() {
        String[][] times = new String[24][60];
        for (int i = 0; i < 24; i++) {
            for (int j = 0; j < 60; j++) {
                if (i < 10) {
                    if (j < 10) {
                        String line = "0" + Integer.toString(i) + "0" + Integer.toString(j) + "00";
                        times[i][j] = line;
                    } else {
                        String line = "0" + Integer.toString(i) + Integer.toString(j) + "00";
                        times[i][j] = line;
                    }
                } else {
                    if (j < 10) {
                        String line = Integer.toString(i) + "0" + Integer.toString(j) + "00";
                        times[i][j] = line;
                    } else {
                        String line = Integer.toString(i) + Integer.toString(j) + "00";
                        times[i][j] = line;
                    }
                }
            }
        }
        return times;
    }

    /**
     * Создаёт новый объект котировки обрезанный по датам, включая и начальную и конечную дату
     * @param quote объект с котировкой
     * @param startDate начальная дата котировки (без учета времени) (включена)
     * @param finishDate конечная дата котировки (без учета времени) (включена)
     * @return обрезанный объект с котировкой
     */
    public static Quote ripQuoteOnlyDate(Quote quote, Calendar startDate, Calendar finishDate) {
        //int stDate = Integer.parseInt(DateTimeUtils.calendarToDate(startDate));
        int stDate = Integer.parseInt(DateTimeUtils.calendarToDate(startDate));
        String stTime = DateTimeUtils.calendarToTime(startDate);
        int finDate = Integer.parseInt(DateTimeUtils.calendarToDate(finishDate));
        String finTime = DateTimeUtils.calendarToTime(finishDate);
        List<String> ticker = new ArrayList<>();
        List<Integer> timeframe = new ArrayList<>();
        List<Integer> date = new ArrayList<>();
        List<String> time = new ArrayList<>();
        List<Double> open = new ArrayList<>();
        List<Double> high = new ArrayList<>();
        List<Double> low = new ArrayList<>();
        List<Double> close = new ArrayList<>();
        List<Integer> volume = new ArrayList<>();

        for (int i = 0; i < quote.getClose().length; i ++) {
            if (quote.getDate()[i] >= stDate && quote.getDate()[i] <= finDate) {
                ticker.add(quote.getTicker()[i]);
                timeframe.add(quote.getTimeframe()[i]);
                date.add(quote.getDate()[i]);
                time.add(quote.getTime()[i]);
                open.add(quote.getOpen()[i]);
                high.add(quote.getHigh()[i]);
                low.add(quote.getLow()[i]);
                close.add(quote.getClose()[i]);
                volume.add(quote.getVolume()[i]);
            }
        }
        return createQuoteFromLists(ticker, timeframe, date, time, open, high, low, close, volume);
    }

    /**
     * Создаёт новый объект котировки с учетом времени начала и конца
     * @param quote объект с котировкой
     * @param startDate начальная дата котировки (с учетом времени) (включена)
     * @param finishDate конечная дата котировки (с учетом времени) (включена)
     * @return обрезанный объект с котировкой
     */
    public static Quote ripQuoteDateTime(Quote quote, Calendar startDate, Calendar finishDate) {
        //int stDate = Integer.parseInt(DateTimeUtils.calendarToDate(startDate));
        int stDate = Integer.parseInt(DateTimeUtils.calendarToDate(startDate));
        String stTime = DateTimeUtils.calendarToTime(startDate);
        int finDate = Integer.parseInt(DateTimeUtils.calendarToDate(finishDate));
        String finTime = DateTimeUtils.calendarToTime(finishDate);
        List<String> ticker = new ArrayList<>();
        List<Integer> timeframe = new ArrayList<>();
        List<Integer> date = new ArrayList<>();
        List<String> time = new ArrayList<>();
        List<Double> open = new ArrayList<>();
        List<Double> high = new ArrayList<>();
        List<Double> low = new ArrayList<>();
        List<Double> close = new ArrayList<>();
        List<Integer> volume = new ArrayList<>();

        for (int i = 0; i < quote.getClose().length; i ++) {
            if (quote.getDate()[i] >= stDate && quote.getDate()[i] <= finDate) {
                if (!((quote.getDate()[i] == stDate && quote.getTime()[i].compareTo(stTime) < 0) ||
                        (quote.getDate()[i] == finDate && quote.getTime()[i].compareTo(finTime) > 0))) {
                    ticker.add(quote.getTicker()[i]);
                    timeframe.add(quote.getTimeframe()[i]);
                    date.add(quote.getDate()[i]);
                    time.add(quote.getTime()[i]);
                    open.add(quote.getOpen()[i]);
                    high.add(quote.getHigh()[i]);
                    low.add(quote.getLow()[i]);
                    close.add(quote.getClose()[i]);
                    volume.add(quote.getVolume()[i]);
                }
            }
        }
        return createQuoteFromLists(ticker, timeframe, date, time, open, high, low, close, volume);
    }

    /**
     * Обертка на конструктор Quote, которая позволяет сознадать объект используя списки, а не массивы данных
     * @return новый объект Quote
     */
    public static Quote createQuoteFromLists(List<String> ticker, List<Integer> timeframe, List<Integer> date, List<String> time,
                                             List<Double> open, List<Double> high, List<Double> low, List<Double> close,
                                             List<Integer> volume) {
        String[] tickerArr = ticker.toArray(new String[0]);
        int[] timeframeArr = timeframe.stream().mapToInt(i -> i).toArray();
        int[] dateArr = date.stream().mapToInt(i -> i).toArray();
        String[] timeArr = time.toArray(new String[0]);
        double[] openArr = open.stream().mapToDouble(i -> i).toArray();
        double[] highArr = high.stream().mapToDouble(i -> i).toArray();
        double[] lowArr = low.stream().mapToDouble(i -> i).toArray();
        double[] closeArr = close.stream().mapToDouble(i -> i).toArray();
        int[] volumeArr = volume.stream().mapToInt(i -> i).toArray();

        return Quote.builder()
                .ticker(tickerArr)
                .timeframe(timeframeArr)
                .date(dateArr)
                .time(timeArr)
                .open(openArr)
                .high(highArr)
                .low(lowArr)
                .close(closeArr)
                .volume(volumeArr)
                .build();
    }


    public static int getFirstDayBar(Quote quote, Calendar date) {
        int day = Integer.parseInt(DateTimeUtils.calendarToDate(date));
        if (quote.getDate()[0] <= day && quote.getDate()[quote.getDate().length - 1] >= day) {
            for (int i = 0; i < quote.getClose().length; i++) {
                if (day <= quote.getDate()[i]) {
                    return i;
                }
            }
        } else {
            try {
                throw new Exception("В котировке отсутствует искомая дата");
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                return 0;
            }
        }
        try {
            throw new Exception("В котировке отсутствует искомая дата");
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            return 0;
        }
    }

    public static int getLastDayBar(Quote quote, Calendar date) {
        int day = Integer.parseInt(DateTimeUtils.calendarToDate(date));
        if (quote.getDate()[0] <= day && quote.getDate()[quote.getDate().length - 1] >= day) {
            for (int i = 1; i < quote.getClose().length; i++) {
                if ((day < quote.getDate()[i]) && (day >= quote.getDate()[i - 1])) {
                    return i - 1;
                }
            }
        }
        long duration = date.getTimeInMillis() - DateTimeUtils.stringDateToCalendar(String.valueOf(quote.getDate()[quote.getDate().length - 1])).getTimeInMillis();
        if (duration > 0 && duration < 432000000) {
            return quote.getDate().length - 1;
        }
        try {
            throw new Exception("В котировке отсутствует искомая дата " + quote.getDate()[0] + " " + quote.getDate()[quote.getDate().length - 1] + " " + DateTimeUtils.calendarToDate(date));
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            return 0;
        }
    }


}
