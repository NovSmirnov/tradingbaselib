package org.smirnovav.tradinglib.utils;

import java.util.List;

public class ServiceUtils {

    private ServiceUtils() {
            }

    public static Class<?> findClass(List<Class<?>> classes, String simpleClassName) {
        for (Class<?> cl : classes) {
            if (cl.getSimpleName().equals(simpleClassName)) {
                return cl;
            }
        }
        return null;
    }

}
