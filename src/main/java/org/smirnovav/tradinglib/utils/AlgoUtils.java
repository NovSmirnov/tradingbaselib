package org.smirnovav.tradinglib.utils;

import org.apache.commons.lang3.reflect.FieldUtils;
import org.smirnovav.tradinglib.enums.LogCases;
import org.smirnovav.tradinglib.scripts.DemoScript;
import org.smirnovav.tradinglib.scripts.ExampleScript;
import org.smirnovav.tradinglib.scripts.Script;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class AlgoUtils {
    private AlgoUtils(){}


    @Deprecated
    public static List<Class<?>> getJarInterfaceClasses(String jarFilePath, String interfaceShortName) {
        List<Class<?>> longList = new ArrayList<>();
        URLClassLoader cl = null;
        try {
            JarFile jarFile = new JarFile(jarFilePath);
            Enumeration<JarEntry> e = jarFile.entries();

            URL[] urls = { new URL("jar:file:" + jarFilePath + "!/") };
            cl = URLClassLoader.newInstance(urls);
            while (e.hasMoreElements()) {
                JarEntry je = e.nextElement();
                if(je.isDirectory() || !je.getName().endsWith(".class")){
                    continue;
                }
                // -6 because of .class
                String className = je.getName().substring(0,je.getName().length()-6);
                className = className.replace('/', '.');
                try {
                    Class<?> c = cl.loadClass(className);
                    longList.add(c);
                } catch (ClassNotFoundException ex) {
                    ex.printStackTrace();
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
        Class<?> myInterface = null;
        List<Class<?>> shortList = new ArrayList<>();
        for (Class<?> c : longList) {
            if (c.isInterface() && c.getSimpleName().equals(interfaceShortName)) {
                myInterface = c;
            }
        }
        for (Class<?> c : longList) {
            Class<?>[] interfaces = c.getInterfaces();
            if (interfaces.length > 0) {
                for (Class<?> interface1 : interfaces) {
                    if (interface1 == myInterface) {
                        shortList.add(c);
                    }
                }
            }
        }
        return shortList;
    }


    /**
     * Создает список классов имплементирующих интерфейс Script данной программы из jar файла
     * @param jarFilePath Путь к jar файлу
     * @return Список классов имплементирующих интерфейс Script данной программы из jar файла
     */
    public static List<Class<?>> getJarScriptInterfaceClasses(String jarFilePath) {
        List<Class<?>> longList = new ArrayList<>();
        URLClassLoader cl = null;
        try {
            JarFile jarFile = new JarFile(jarFilePath);
            Enumeration<JarEntry> e = jarFile.entries();

            URL[] urls = { new URL("jar:file:" + jarFilePath + "!/") };
            cl = URLClassLoader.newInstance(urls);
            while (e.hasMoreElements()) {
                JarEntry je = e.nextElement();
                if(je.isDirectory() || !je.getName().endsWith(".class")){
                    continue;
                }
                // -6 because of .class
                String className = je.getName().substring(0,je.getName().length()-6);
                className = className.replace('/', '.');
                try {
                    ClassLoader scl = ClassLoader.getSystemClassLoader();
                    Class<?> c = cl.loadClass(className);
                    Class<?>[] ii = c.getInterfaces();
                    for (Class<?> dd : ii) {
                        if (dd == Script.class) {
                            longList.add(c);
                        }
                    }
                } catch (ClassNotFoundException ex) {
                    ex.printStackTrace();
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
        return longList;
    }

    /**
     * Загружает демо-алгоритмы
     * @return Список классов демо-алгоритмов
     */
    public static List<Class<?>> getInnerScriptInterfaceClasses() {
        List<Class<?>> result = new ArrayList<>();
        result.addAll(List.of(ExampleScript.class, DemoScript.class));
        ClassLoader cl = ClassLoader.getSystemClassLoader();
//        try {
//            result.add(cl.loadClass("org.smirnovav.tradinglib.scripts.ExampleScript"));
//            result.add(cl.loadClass("org.smirnovav.tradinglib.scripts.DemoScript"));
//        } catch (ClassNotFoundException e) {
//            e.printStackTrace();
//        }
        return result;
    }


    /**
     * Создает одну строку из всех публичных строковых полей объекта от интерфейса Script
     * @param script Объект интерфейса Script
     * @return Одну строку из всех публичных строковых полей объекта от интерфейса Script
     */
    public static String getDescription(Script script) {
        Class<?> workClass = script.getClass();
        List<Field> fields = FieldUtils.getAllFieldsList(workClass);
        List<Field> stringFields = new ArrayList<>();
        for (Field field : fields) {
            if (field.getType().getSimpleName().equals("String")) {
                stringFields.add(field);
            }
        }
        StringBuilder builder = new StringBuilder();
        try {
            for (Field field : stringFields) {
                String str = (String) field.get(script);
                builder.append(str).append("\n");
            }
        } catch (IllegalAccessException e) {
            e.printStackTrace();
            return LogCases.WARN + " Возможно, описание алгоритма непублично";
        }
        return builder.toString();
    }
}
