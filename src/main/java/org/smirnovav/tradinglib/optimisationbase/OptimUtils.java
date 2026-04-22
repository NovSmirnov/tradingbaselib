package org.smirnovav.tradinglib.optimisationbase;

import org.apache.commons.lang3.ClassUtils;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.smirnovav.tradinglib.scripts.Script;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class OptimUtils {



    /**
     * Создает список объектов NamedOptimProperty из объекта, созданного от интерфейса Script
     * @param script Объект интерфейса Script
     * @return Cписок объектов NamedOptimProperty из объекта, созданного от интерфейса Script
     */
    public static List<NamedOptimProperty> getOptimProperties(Script script) {
        Class<?> workClass = script.getClass();
        List<Field> fields = FieldUtils.getAllFieldsList(workClass);
        List<Field> optimPropertyFields = new ArrayList<>();
        for (Field field : fields) {
            if (field.getType().getSimpleName().equals("OptimProperty")) {
                optimPropertyFields.add(field);
            }
        }
        List<NamedOptimProperty> result = new ArrayList<>();
        try {
            for (Field field : optimPropertyFields) {
                OptimProperty property = (OptimProperty) field.get(script);

                NamedOptimProperty namedOptimProperty = new NamedOptimProperty(property.getValue(), property.getInitialValue(),
                        property.getFinishValue(), property.getStepValue(), field.getDeclaringClass().getSimpleName() + "." + field.getName());
                result.add(namedOptimProperty);
            }
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        return result;
    }


    /**
     * Помещает значения параметров оптимизаци в объект интерфейса Script
     * @param script Объет торгового скрипта для помещения в него параметров оптимизации
     * @param guiOptimProperties Список параметров для оптимизации торгового алгоритма
     */
    public static void setOptimPropertiesToScript(Script script, List<NamedOptimProperty> guiOptimProperties) {
        Class<?> workClass = script.getClass();
        List<Field> fields = FieldUtils.getAllFieldsList(workClass);
        for (Field field : fields) {
            for (NamedOptimProperty property : guiOptimProperties) {
                if (field.getName().equals(property.getName())) {
                    try {
                        FieldUtils.writeField(field, script, (OptimProperty) property);
                    } catch (IllegalAccessException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }


    /**
     * Создаёт из списков диапазонов параметров алгоритма для оптимизации списки конкретных значений для каждого параметра
     * @param optimisationRanges Списки диапазонов параметров алгоритма для оптимизации
     * @return Список списков конкретных значений для каждого параметра алгоритма
     */
    private static List<List<Double>> getParameterLists(List<double[]> optimisationRanges) {
        List<List<Double>> parametersLists = new ArrayList<>(optimisationRanges.size());
        for (int i = 0; i < optimisationRanges.size(); i++) {
            List<Double> values = new ArrayList<>();
            for (double j = optimisationRanges.get(i)[0]; j <= optimisationRanges.get(i)[1]; j += optimisationRanges.get(i)[2]) {
                values.add(j);
            }
            parametersLists.add(values);
        }
        return parametersLists;
    }

    /**
     * Создаёт список всех возможных сочетаний параметров алгоритма (Используется для оптимизации алгоритма)
     * @param parameterLists Список списков конкретных значений для каждого параметра алгоритма
     * @return Список всех возможных сочетаний параметров алгоритма
     */
    private static List<List<Double>> getParametersEnum(List<List<Double>> parameterLists) {
        int numberOfEnums = 1; //Общее количество наборов параметров
        for (int i = 0; i < parameterLists.size(); i++) {
            numberOfEnums *= parameterLists.get(i).size();
        }

        List<Integer> numOfParameters = new ArrayList<>();
        for (List<Double> list : parameterLists) {
            numOfParameters.add(list.size());
        }

        List<List<Double>> parametersEnum = new ArrayList<>();
        int remOfDiv; //Остаток от деления
        for (int i = 0; i < numberOfEnums; i++) {
            List<Double> parameterKit = new ArrayList<>();
            int localNumber = i;
            for (int j = 0; j < numOfParameters.size(); j++) {
                remOfDiv = localNumber % parameterLists.get(j).size();
                localNumber = localNumber / parameterLists.get(j).size();
                parameterKit.add(parameterLists.get(j).get(remOfDiv));
            }
            parametersEnum.add(parameterKit);
        }
        return parametersEnum;
    }


    @Deprecated
    public static List<Field> openCls(Class<?> cls) {
        List<Field> fields = new ArrayList<>();
        for(Field field : FieldUtils.getAllFieldsList(cls)) {
            if(ClassUtils.isPrimitiveOrWrapper(field.getType())) {
                fields.add(field);
            }
            else {
                fields.addAll(openCls(field.getType()));
            }
        }
        return fields;
    }

}
