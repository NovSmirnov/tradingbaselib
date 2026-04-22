package org.smirnovav.tradinglib.utils;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.smirnovav.tradinglib.enums.QuoteTimeUnits;
import org.smirnovav.tradinglib.securities.Quote;
import org.smirnovav.tradinglib.securities.QuoteRow;

import java.util.*;

public class QuoteCompressor {

    public static Quote compress(QuoteTimeUnits quoteTimeUnits, int value, Quote quote) {
        if (quoteTimeUnits.getValue() == 1 && value <= 60) {
            return compressToMinutesLessThan60(quote, value);

        } else if (quoteTimeUnits.getValue() == 2 && value <= 24) {
            Quote compressed = compressToMinutesLessThan60(quote, 60);
            return compressToHours(compressed, value);
        } else  if (quoteTimeUnits.getValue() == 3 && value <= 1) {
            Quote compressed = compressToMinutesLessThan60(quote, 60);
            return compressToHours(compressed, 24);
        }
        return null;
    }

    public static Quote compress(QuoteTimeUnits quoteTimeUnits, int value, Quote quote, Calendar startDate, Calendar finishDate) {
        Quote rippedQuote = QuoteUtils.ripQuoteOnlyDate(quote, startDate, finishDate);
        if (quoteTimeUnits.getValue() == 1 && value <= 60) {
            return compressToMinutesLessThan60(rippedQuote, value);

        } else if (quoteTimeUnits.getValue() == 2 && value <= 24) {
            Quote compressed = compressToMinutesLessThan60(rippedQuote, 60);
            return compressToHours(compressed, value);
        } else  if (quoteTimeUnits.getValue() == 3 && value <= 1) {
            Quote compressed = compressToMinutesLessThan60(rippedQuote, 60);
            return compressToHours(compressed, 24);
        }
        return null;
    }



    private static Quote compressToHours(Quote hourQuote, int timeframeInHours) {
        if (timeframeInHours == 1) {
            return hourQuote;
        }

        int currentDate = hourQuote.getDate()[0];
        List<Integer> currentDateIndexes = new ArrayList<>();

        List<String> ticker = new ArrayList<>();
        List<Integer> timeframe = new ArrayList<>();
        List<Integer> date = new ArrayList<>();
        List<String> time = new ArrayList<>();
        List<Double> open = new ArrayList<>();
        List<Double> high = new ArrayList<>();
        List<Double> low = new ArrayList<>();
        List<Double> close = new ArrayList<>();
        List<Integer> volume = new ArrayList<>();
        for (int i = 0; i < hourQuote.getClose().length; i++) {
            if (hourQuote.getDate()[i] == currentDate && i != hourQuote.getClose().length - 1) {
                currentDateIndexes.add(i);
            } else  {
                if (i == hourQuote.getClose().length - 1) {
                    currentDateIndexes.add(i);
                }
                ListQuote listQuote  = getCompressedDayQuote(hourQuote, currentDateIndexes, timeframeInHours);
                ticker.addAll(listQuote.getTicker());
                timeframe.addAll(listQuote.getTimeframe());
                date.addAll(listQuote.getDate());
                time.addAll(listQuote.getTime());
                open.addAll(listQuote.getOpen());
                high.addAll(listQuote.getHigh());
                low.addAll(listQuote.getLow());
                close.addAll(listQuote.getClose());
                volume.addAll(listQuote.getVolume());
                currentDateIndexes.clear();
                currentDateIndexes.add(i);
                currentDate = hourQuote.getDate()[i];
            }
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

    private static Quote compressToMinutesLessThan60(Quote quote, int newTimeFrame) {
        int currentDate = quote.getDate()[0];
        int currentHour = getHour(quote.getTime()[0]);
        List<Integer> currentHourIndexes = new ArrayList<>();
        List<Integer> currentDateIndexes = new ArrayList<>();

        List<String> ticker = new ArrayList<>();
        List<Integer> timeframe = new ArrayList<>();
        List<Integer> date = new ArrayList<>();
        List<String> time = new ArrayList<>();
        List<Double> open = new ArrayList<>();
        List<Double> high = new ArrayList<>();
        List<Double> low = new ArrayList<>();
        List<Double> close = new ArrayList<>();
        List<Integer> volume = new ArrayList<>();



        for (int i = 0; i < quote.getClose().length; i++) {
            if (quote.getDate()[i] == currentDate && getHour(quote.getTime()[i]) == currentHour && i != quote.getClose().length - 1) {
                currentHourIndexes.add(i);
                currentDateIndexes.add(i);
            } else if ((quote.getDate()[i] == currentDate && getHour(quote.getTime()[i]) != currentHour)) {
                ListQuote listQuote = getCompressedHourQuote(quote, currentHourIndexes, newTimeFrame);
                ticker.addAll(listQuote.getTicker());
                timeframe.addAll(listQuote.getTimeframe());
                date.addAll(listQuote.getDate());
                time.addAll(listQuote.getTime());
                open.addAll(listQuote.getOpen());
                high.addAll(listQuote.getHigh());
                low.addAll(listQuote.getLow());
                close.addAll(listQuote.getClose());
                volume.addAll(listQuote.getVolume());
                currentHourIndexes.clear();
                currentDateIndexes.clear();
                currentHourIndexes.add(i); //Добавил
                currentHour = getHour(quote.getTime()[i]);

            } else if (quote.getDate()[i] != currentDate){
                ListQuote listQuote = getCompressedHourQuote(quote, currentHourIndexes, newTimeFrame);
                ticker.addAll(listQuote.getTicker());
                timeframe.addAll(listQuote.getTimeframe());
                date.addAll(listQuote.getDate());
                time.addAll(listQuote.getTime());
                open.addAll(listQuote.getOpen());
                high.addAll(listQuote.getHigh());
                low.addAll(listQuote.getLow());
                close.addAll(listQuote.getClose());
                volume.addAll(listQuote.getVolume());
                currentHourIndexes.clear();
                currentDateIndexes.clear();
                currentHourIndexes.add(i);
                currentDateIndexes.add(i);
                currentHour = getHour(quote.getTime()[i]);
                currentDate = quote.getDate()[i];
            } else if (i == quote.getClose().length - 1) {
                currentHourIndexes.add(i);
                ListQuote listQuote = getCompressedHourQuote(quote, currentHourIndexes, newTimeFrame);
                ticker.addAll(listQuote.getTicker());
                timeframe.addAll(listQuote.getTimeframe());
                date.addAll(listQuote.getDate());
                time.addAll(listQuote.getTime());
                open.addAll(listQuote.getOpen());
                high.addAll(listQuote.getHigh());
                low.addAll(listQuote.getLow());
                close.addAll(listQuote.getClose());
                volume.addAll(listQuote.getVolume());
            }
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

    private static ListQuote getCompressedDayQuote(Quote hourQuote, List<Integer> dayIndexes, int newHoursTimeframe) {
        List<String> ticker = new ArrayList<>();
        List<Integer> timeframe = new ArrayList<>();
        List<Integer> date = new ArrayList<>();
        List<String> time = new ArrayList<>();
        List<Double> open = new ArrayList<>();
        List<Double> high = new ArrayList<>();
        List<Double> low = new ArrayList<>();
        List<Double> close = new ArrayList<>();
        List<Integer> volume = new ArrayList<>();
        HashMap<Integer, List<QuoteRow>> map = new HashMap<>();
        for (Integer index : dayIndexes) {
            int hour = getHour(hourQuote.getTime()[index]);
            int key = hour / newHoursTimeframe;
            if (map.containsKey(key)) {
                map.get(key).add(getRow(hourQuote, index));
            } else {
                List<QuoteRow> rows = new ArrayList<>();
                rows.add(getRow(hourQuote, index));
                map.put(key, rows);
            }
        }
        List<Integer> keysList = new ArrayList<>();
        keysList.addAll(map.keySet());
        Collections.sort(keysList);
        for (Integer keyNumber : keysList) {
            QuoteRow compressedRow = getCompressedRow(map.get(keyNumber), newHoursTimeframe);
            ticker.add(compressedRow.getTicker());
            timeframe.add(compressedRow.getTimeframe() * 60);
            date.add(compressedRow.getDate());
            time.add((String.valueOf(keyNumber * newHoursTimeframe).length() < 2 ? "0" + keyNumber * newHoursTimeframe : keyNumber * newHoursTimeframe) + "0000");
            open.add(compressedRow.getOpen());
            high.add(compressedRow.getHigh());
            low.add(compressedRow.getLow());
            close.add(compressedRow.getClose());
            volume.add(compressedRow.getVolume());
        }
        return new ListQuote(ticker, timeframe, date, time, open, high, low, close, volume);




    }

    private static ListQuote getCompressedHourQuote(Quote quote, List<Integer> hourIndexes, int newMinutesTimeframe) {
        List<String> ticker = new ArrayList<>();
        List<Integer> timeframe = new ArrayList<>();
        List<Integer> date = new ArrayList<>();
        List<String> time = new ArrayList<>();
        List<Double> open = new ArrayList<>();
        List<Double> high = new ArrayList<>();
        List<Double> low = new ArrayList<>();
        List<Double> close = new ArrayList<>();
        List<Integer> volume = new ArrayList<>();

        HashMap<Integer, List<QuoteRow>> map = new HashMap<>();
        for (Integer index : hourIndexes) {
            int minute = getMinute(quote.getTime()[index]);
            int key = minute / newMinutesTimeframe;
            if (map.containsKey(key)) {
                map.get(key).add(getRow(quote, index));
            } else {
                List<QuoteRow> rows = new ArrayList<>();
                rows.add(getRow(quote, index));
                map.put(key, rows);
            }
        }

        List<Integer> keysList = new ArrayList<>();
        keysList.addAll(map.keySet());
        Collections.sort(keysList);
        for (Integer keyNumber : keysList) {
            QuoteRow compressedRow = getCompressedRow(map.get(keyNumber), newMinutesTimeframe);
            ticker.add(compressedRow.getTicker());
            timeframe.add(compressedRow.getTimeframe());
            date.add(compressedRow.getDate());
            time.add(compressedRow.getTime());
            open.add(compressedRow.getOpen());
            high.add(compressedRow.getHigh());
            low.add(compressedRow.getLow());
            close.add(compressedRow.getClose());
            volume.add(compressedRow.getVolume());
        }
        return new ListQuote(ticker, timeframe, date, time, open, high, low, close, volume);
    }

    private static QuoteRow getRow(Quote quote, int index) {
        return QuoteRow.builder()
                .ticker(quote.getTicker()[index])
                .timeframe(quote.getTimeframe()[index])
                .date(quote.getDate()[index])
                .time(quote.getTime()[index])
                .open(quote.getOpen()[index])
                .high(quote.getHigh()[index])
                .low(quote.getLow()[index])
                .close(quote.getClose()[index])
                .volume(quote.getVolume()[index])
                .build();
    }

    private static QuoteRow getCompressedRow(List<QuoteRow> quoteRows, int timeframe) {
        double max = 0;
        double min = quoteRows.get(0).getLow();
        int fullVolume = 0;
        for (int i = 0; i < quoteRows.size(); i++) {
            if (max < quoteRows.get(i).getHigh()) {
                max = quoteRows.get(i).getHigh();
            }
            if (min > quoteRows.get(i).getLow()) {
                min = quoteRows.get(i).getLow();
            }
            fullVolume += quoteRows.get(i).getVolume();
        }
        return QuoteRow.builder()
                .ticker(quoteRows.get(0).getTicker())
                .timeframe(timeframe)
                .date(quoteRows.get(0).getDate())
                .time(getCompressedBarTime(quoteRows.get(0).getTime(), timeframe))
                .open(quoteRows.get(0).getOpen())
                .high(max)
                .low(min)
                .close(quoteRows.get(quoteRows.size() - 1).getClose())
                .volume(fullVolume)
                .build();
    }

    private static String getCompressedBarTime(String time, int timeframe) {
        int minute = getMinute(time);
        int multiplier = minute / timeframe;
        int beginMinute = multiplier * timeframe;
        String hour = time.substring(0, 2);
        String second = time.substring(4, 6);
        String strMinute = String.valueOf(beginMinute).length() == 2 ? String.valueOf(beginMinute) : "0" + String.valueOf(beginMinute);
        return hour + strMinute + second;
    }

    private static int getHour(String time) {
        if (time.length() == 5) {
            return Integer.parseInt(time.substring(0, 1));
        } else {
            return Integer.parseInt(time.substring(0, 2));
        }
    }

    private static int getMinute(String time) {
        if (time.length() == 5) {
            return Integer.parseInt(time.substring(1, 3));
        } else {
//            System.out.println(Integer.parseInt(time.substring(2, 3)));
            return Integer.parseInt(time.substring(2, 4));
        }
    }


    @Getter
    @AllArgsConstructor
    private static class ListQuote {
        private List<String> ticker = new ArrayList<>();
        private List<Integer> timeframe = new ArrayList<>();
        private List<Integer> date = new ArrayList<>();
        private List<String> time = new ArrayList<>();
        private List<Double> open = new ArrayList<>();
        private List<Double> high = new ArrayList<>();
        private List<Double> low = new ArrayList<>();
        private List<Double> close = new ArrayList<>();
        private List<Integer> volume = new ArrayList<>();
    }














}
