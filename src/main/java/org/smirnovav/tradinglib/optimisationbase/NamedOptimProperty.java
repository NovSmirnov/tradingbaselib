package org.smirnovav.tradinglib.optimisationbase;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
@ToString
public class NamedOptimProperty extends OptimProperty{
    private String name;

    public NamedOptimProperty(double value, double initialValue, double finishValue, double stepValue, String name) {
        super(value, initialValue, finishValue, stepValue);
        this.name = name;
    }

    public NamedOptimProperty(String name) {
        this.name = name;
    }

    public String getNamedMainValue() {
        return name + " = " + getValue();
    }

    public List<Double> getAllParameterVariants() {
        List<Double> result = new ArrayList<>();
        for (double i = getInitialValue(); i <= getFinishValue(); i+=getStepValue()) {
            result.add(i);
        }
        return result;
    }


    public String getSimpleName() {
        String[] names = name.split("\\.");
        return names[names.length - 1];
    }

}
