package org.smirnovav.tradinglib.securities;

import lombok.Getter;
import lombok.NoArgsConstructor;
import org.smirnovav.tradinglib.enums.QuoteTimeUnits;
import org.smirnovav.tradinglib.utils.DateTimeUtils;
import org.smirnovav.tradinglib.utils.MathUtils;
import org.smirnovav.tradinglib.utils.QuoteCompressor;
import org.smirnovav.tradinglib.utils.QuoteUtils;

import java.util.Calendar;

@Getter
@NoArgsConstructor
public class Security {

    private Quote originalQuote;
    private Quote quote;
    private Integer compressedFromTimeframeInMinutes;
    private Integer numberOfBarsBeforeCompression;
    private PositionsList positions = new PositionsList();
//    private ResultCounter currentFinancialResult;
    private Position marketPosition;
    private ToolInfo toolInfo; // Информация о торгующемся инструменте



//    public Security(Quote quote, ToolInfo toolInfo) {
//        this.quote = quote;
//        this.toolInfo = toolInfo;
//        setMarketPosition();
//    }
    public Security(Quote originalQuote, Quote quote, ToolInfo toolInfo) {
        this.quote = quote;
        this.toolInfo = toolInfo;
        this.originalQuote = originalQuote;
        setMarketPosition();
    }

    private Security(Quote originalQuote, Quote quote, ToolInfo toolInfo, Integer compressedFromTimeframeInMinutes,
                     Integer numberOfBarsBeforeCompression) {
        this.quote = quote;
        this.toolInfo = toolInfo;
        this.originalQuote = originalQuote;
        this.compressedFromTimeframeInMinutes = compressedFromTimeframeInMinutes;
        this.numberOfBarsBeforeCompression = numberOfBarsBeforeCompression;
        setMarketPosition();

    }

    /**
     * Сжимает котировку до нужного таймфрейма в минутах (теоритически можно и разжать, если оригинальный таймфрейм меньшего размера)
     * @param newTimeframeInMinutes Новый таймфрейм в минутах
     * @return Новый объект Security, содержаший сжатую котировку, а так же информацию о таймфрейме исходой коитровки и количество баров в ней
     */
    public Security compress(int newTimeframeInMinutes) {
        Calendar firstDate = DateTimeUtils.stringDateToCalendar(String.valueOf(quote.getDate()[0]));
        Calendar secondDate = DateTimeUtils.stringDateToCalendar(String.valueOf(quote.getDate()[quote.getDate().length - 1]));
        Quote ripedQuote = QuoteUtils.ripQuoteOnlyDate(originalQuote, firstDate, secondDate);
        return new Security(ripedQuote, QuoteCompressor.compress(QuoteTimeUnits.MINUTE, newTimeframeInMinutes,
                ripedQuote), toolInfo, quote.getTimeframe()[1], quote.getClose().length);
    }

    public double[] decompress(double[] compressedArray) {
        return MathUtils.decompressIndicator(compressedArray, numberOfBarsBeforeCompression);
    }

    public int barsCount() {
        return quote.getClose().length;
    }

    public String[] getTickers() {
        return quote.getTicker();
    }

    public int[] getTimeFrames() {
        return quote.getTimeframe();
    }

    public int[] getDates() {
        return quote.getDate();
    }

    public String[] getTimes() {
        return quote.getTime();
    }

    public double[] getOpens() {
        return quote.getOpen();
    }

    public double[] getHighs() {
        return quote.getHigh();
    }

    public double[] getLows() {
        return quote.getLow();
    }

    public double[] getCloses() {
        return quote.getClose();
    }

    public int[] getVolumes() {
        return quote.getVolume();
    }

    /**
     * Возвращает дату и время бара в по номеру в формате GregorianCalendar
     * @param barNum Номер бара
     * @return Дату и время бара в по номеру в формате GregorianCalendar
     */
    public Calendar getBarsDateTime(int barNum) {
        return DateTimeUtils.twoStringsToCalendar(String.valueOf(quote.getDate()[barNum]), quote.getTime()[barNum]);
    }

    private void setMarketPosition() {
        marketPosition = Position.builder()
                .initialBar(0)
                .finishBar(barsCount() - 1)
                .isActive(false)
                .isLong(true)
                .entryPrice(getOpens()[0])
                .averageEntryPrice(getOpens()[0])
                .closePrice(getCloses()[barsCount() - 1])
                .initialSignalName("MarketOpen")
                .closeSignalName("MarketClose")
                .numberOfLots(1)
                .exitCommission(toolInfo.getCommissionInQuoteUnits())
                .exitCommission(toolInfo.getCommissionInQuoteUnits())
                .security(this)
                .build();
    }

    public void setOriginalQuote(Quote originalQuote) {
        this.originalQuote = originalQuote;
    }

    public void setQuote(Quote quote) {
        this.quote = quote;
    }

    public void setPositions(PositionsList positions) {
        this.positions = positions;
    }

    public void buyAtMarket(int barNum, int numberOfLots, String signalName) {
        Position position = Position.builder()
                .initialBar(barNum)
                .isLong(true)
                .isActive(true)
                .initialSignalName(signalName)
                .numberOfLots(numberOfLots)
                .entryCommission(toolInfo.getCommissionInQuoteUnits())
                .entryPrice(quote.getOpen()[barNum])
                .averageEntryPrice(quote.getOpen()[barNum])
                .security(this)
                .build();
        positions.addNewPosition(position);
    }

    public void sellAtMarket(int barNum, int numberOfLots, String signalName) {
        Position position = Position.builder()
                .initialBar(barNum)
                .isLong(false)
                .isActive(true)
                .initialSignalName(signalName)
                .numberOfLots(numberOfLots)
                .entryCommission(toolInfo.getCommissionInQuoteUnits())
                .entryPrice(quote.getOpen()[barNum])
                .averageEntryPrice(quote.getOpen()[barNum])
                .security(this)
                .build();
        positions.addNewPosition(position);
    }

    public void cleanPositions() {
        positions.cleanPositions();
    }

}
