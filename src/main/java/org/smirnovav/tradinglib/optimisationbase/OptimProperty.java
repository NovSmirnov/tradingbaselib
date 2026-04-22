package org.smirnovav.tradinglib.optimisationbase;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class OptimProperty {
    private double value;
    private double initialValue;
    private double finishValue;
    private double stepValue;
}
