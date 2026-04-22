package org.smirnovav.tradinglib.optimisationbase;

import org.apache.commons.lang3.reflect.FieldUtils;
import org.smirnovav.tradinglib.scripts.Script;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class ParametersKit {
    private List<NamedOptimProperty> optimProperties;

    public ParametersKit(List<NamedOptimProperty> optimProperties) {
        this.optimProperties = optimProperties;
    }

    public List<NamedOptimProperty> getOptimProperties() {
        return optimProperties;
    }

    /**
     * Создаёт список всех возможных сочетаний параметров алгоритма (Используется для оптимизации алгоритма)
     * @return Список всех возможных сочетаний параметров алгоритма
     */
    public List<ParametersKit> getAllParametersKits() {
        int numberOfEnums = 1; //Общее количество наборов параметров
        for (NamedOptimProperty property : optimProperties) {
            numberOfEnums *= property.getAllParameterVariants().size();
        }
        List<ParametersKit> parametersKits = new ArrayList<>();
        List<List<Double>> parameterLists = getKitForEachParameter();
        int remOfDiv; //Остаток от деления
        for (int i = 0; i < numberOfEnums; i++) {
            List<NamedOptimProperty> properties = new ArrayList<>();
            int localNumber = i;
            for (int j = 0; j < optimProperties.size(); j++) {
                remOfDiv = localNumber % parameterLists.get(j).size();
                localNumber = localNumber / parameterLists.get(j).size();
                properties.add(new NamedOptimProperty(parameterLists.get(j).get(remOfDiv),
                                optimProperties.get(j).getInitialValue(), optimProperties.get(j).getFinishValue(),
                        optimProperties.get(j).getStepValue(), optimProperties.get(j).getName()));
            }
            parametersKits.add(new ParametersKit(properties));
        }
        return parametersKits;
    }

    /**
     * Создает списки параметров для оптимизации развивая их по программным потокам
     * @param numberOfThreads Количество потоков, в которых будет производиться оптимизация
     * @return Список со списками параметров для оптимизации
     */
    public List<List<ParametersKit>> getAllParametersKitsForThreads(int numberOfThreads) {
        List<ParametersKit> parametersKitList = getAllParametersKits();
        int[] connectingPoints = new int[numberOfThreads];
        List<List<ParametersKit>> result = new ArrayList<>();
        for (int i = 0; i < numberOfThreads; i++) {
            connectingPoints[i] = (parametersKitList.size() / numberOfThreads) * (i + 1);
            List<ParametersKit> sublist = new ArrayList<>();
            if ( i == 0) {
                for (int j = 0; j < connectingPoints[i]; j++) {
                    sublist.add(parametersKitList.get(j));
                }
            } else if (i == numberOfThreads - 1) {
                for (int j = connectingPoints[i - 1]; j < parametersKitList.size(); j++) {
                    sublist.add(parametersKitList.get(j));
                }
            } else {
                for (int j = connectingPoints[i - 1]; j < connectingPoints[i]; j++) {
                    sublist.add(parametersKitList.get(j));
                }
            }
            result.add(sublist);
        }
        return result;
    }

    /**
     * Записывает параметры оптимизации поля optimProperties в объект script, если они соответствуют друг другу
     * @param script Объект торгового алгоритма
     * @return true - удачное запись параметров, false - неудачная запись параметров.
     */
    public boolean setParametersToScript(Script script) {
        Class<?> workClass = script.getClass();
        List<Field> fields = FieldUtils.getAllFieldsList(workClass);
        int numberOfOptimPropertyField = 0;
        for (Field field : fields) {
            if (field.getType().getSimpleName().equals("OptimProperty")) {
                numberOfOptimPropertyField++;
            }
        }
        if (numberOfOptimPropertyField != optimProperties.size()) {
            return false;
        }
        for (Field field : fields) {
            for (NamedOptimProperty property : optimProperties) {
                if (field.getName().equals(property.getSimpleName())) {
                    try {
                        FieldUtils.writeField(field, script, property);
                    } catch (IllegalAccessException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
        return true;
    }

    /**
     *
     * @return Количество всех возможных сочетаний параметров оптимизации
     */
    public int getMaxIterations() {
        return getAllParametersKits().size();
    }

    /**
     * Создает список списков с числовыми значениями всех параметров оптимизации. Каждый вложенный список содержит
     * значение параметра по умолчанию, начальное значение, конечное значение, шаг изменения параметра при оптимизации
     * @return Список списков с числовыми значениями всех параметров оптимизации.
     */
    private List<List<Double>> getKitForEachParameter() {
        List<List<Double>> resultList = new ArrayList<>();
        for (NamedOptimProperty property : optimProperties) {
            resultList.add(property.getAllParameterVariants());
        }
        return resultList;
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < optimProperties.size(); i++) {
            String str = optimProperties.get(i).getName() + "-" + optimProperties.get(i).getValue() + "-" +
                    optimProperties.get(i).getInitialValue() + "-" + optimProperties.get(i).getFinishValue() +
                    "-" + optimProperties.get(i).getStepValue() + "_";
            builder.append(str);
        }
        return builder.toString();
    }


}
