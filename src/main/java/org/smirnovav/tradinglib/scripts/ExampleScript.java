package org.smirnovav.tradinglib.scripts;

import org.smirnovav.tradinglib.enums.LogCases;
import org.smirnovav.tradinglib.indicators.SeriesIndicators;
import org.smirnovav.tradinglib.optimisationbase.OptimProperty;
import org.smirnovav.tradinglib.securities.Context;
import org.smirnovav.tradinglib.securities.Position;
import org.smirnovav.tradinglib.securities.Security;
import org.smirnovav.tradinglib.securities.contextinterfaces.DoubleArrayOperator;

public class ExampleScript implements Script{
    public OptimProperty fastSmaPeriod = new OptimProperty(10, 10, 200, 10);
    public OptimProperty slowSmaPeriod = new OptimProperty(50, 10, 200, 10);
    public OptimProperty stopLoss = new OptimProperty(0.5, 0.3, 1.5, 0.3);
    public OptimProperty multiplier = new OptimProperty(1.5, 1.5, 3.5, 0.5);

    public String description = "Торговый алгоритм основанный на пересечении двух простых скользящих средних,\n" +
            "с трейл-стоп-лоссом и тейк-профитом.\n" +
            "Параметры:\n" +
            "1) FastSmaPeriod - Период быстрой простой скользящей средней;\n" +
            "2) SlowSmaPeriod - Период медленной простой скользящей средней;\n" +
            "3) StopLoss - Стоп-лосс в процентах от цены открытия;\n" +
            "4) Multiplier - Мультипликатор для расчёта цены тейк-профита от размера стоп-лосса в процентах;\n" +
            "\n";

    @Override
    public void execute(Context ctx, Security sec) {
        if (fastSmaPeriod.getValue() >= slowSmaPeriod.getValue()) {
            return;
        }

        double[] fastSma = ctx.getData("SMA", new String[]{String.valueOf(fastSmaPeriod)}, new DoubleArrayOperator() {
            @Override
            public double[] getList() {
                return SeriesIndicators.sma(sec.getQuote().getClose(), (int) fastSmaPeriod.getValue());
            }
        });

        double[] slowSma = ctx.getData("SMA", new String[]{String.valueOf(slowSmaPeriod)}, new DoubleArrayOperator() {
            @Override
            public double[] getList() {
                return SeriesIndicators.sma(sec.getQuote().getClose(), (int) slowSmaPeriod.getValue());
            }
        });
//        System.out.println(fastSmaPeriod.getValue() + " " + slowSmaPeriod.getValue() + " " + stopLoss.getValue() + " " + multiplier.getValue());
        int start = ctx.getStartBar() + 1;
        int finish = ctx.getFinishBar() - 1;
        int startMax = (int) Math.max(fastSmaPeriod.getValue(), slowSmaPeriod.getValue());
//        start = startMax;
//        start = 100;
//        finish = 7000;
        for (int i = start; i < finish; i++) {
            Position le = sec.getPositions().getLastActiveForSignal("LE");
            Position se = sec.getPositions().getLastActiveForSignal("SE");

            boolean leReal = fastSma[i - 1] <= slowSma[i - 1] && fastSma[i] > slowSma[i];
            boolean seReal = fastSma[i - 1] >= slowSma[i - 1] && fastSma[i] < slowSma[i];

            if (le == null && se == null) {
                if (leReal) {
                    sec.buyAtMarket(i + 1, 1, "LE");
                } else if (seReal) {
                    sec.sellAtMarket(i + 1, 1, "SE");
                }
            } else if (le != null && se == null) {
                if (i == finish - 1) {
                    le.closeAtPrice(i + 1,sec.getCloses()[i + 1], "LXE");
                }
                double stop = le.getEntryPrice() - le.getEntryPrice() * stopLoss.getValue() / 100;
                double take = le.getEntryPrice() + le.getEntryPrice() * (stopLoss.getValue() * multiplier.getValue() / 100);
                le.closeAtStop(i + 1, stop, "LXS");
                le.closeAtProfit(i + 1, take, "LXT");
            } else if (le == null && se != null) {
                if (i == finish - 1) {
                    se.closeAtPrice(i + 1,sec.getCloses()[i + 1], "SXE");
                }
                double stop = se.getEntryPrice() + se.getEntryPrice() * stopLoss.getValue() / 100;
                double take = se.getEntryPrice() - se.getEntryPrice() * (stopLoss.getValue() * multiplier.getValue() / 100);
                se.closeAtStop(i + 1, stop, "SXS");
                se.closeAtProfit(i + 1, take, "SXT");
            }
        }
        if (!ctx.isOptimisation() && !ctx.isForwardOptimisation()) {
            ctx.log("Алгоритм " + this.getClass().getName() + " успешно отработал!", LogCases.SCRIPT);
        }
    }
}
