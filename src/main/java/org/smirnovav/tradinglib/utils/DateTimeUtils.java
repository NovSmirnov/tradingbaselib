package org.smirnovav.tradinglib.utils;

import org.apache.commons.lang3.time.DateFormatUtils;
import org.smirnovav.tradinglib.securities.Position;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.GregorianCalendar;

public class DateTimeUtils {
    private DateTimeUtils() {

    }

    /**
     * Конвертирует две строки с датой и временем из котировки в формате finam в объект класса GregorianCalendar
     * @param date Дата в формате строки yyyyMMdd
     * @param time Время в формате строки hhmmss
     * @return Объект класса GregorianCalendar
     */
    public static Calendar twoStringsToCalendar(String date, String time) {
        if ((date.length() == 8) && (time.length() == 6)) {
            String hh = time.substring(0, 2);
            String mm = time.substring(2, 4);
            String ss = time.substring(4, 6);
            String yyyy = date.substring(0, 4);
            String mM = date.substring(4, 6);
            String dd = date.substring(6, 8);
            try {
                int ihh = Integer.parseInt(hh);
                int imm = Integer.parseInt(mm);
                int iss = Integer.parseInt(ss);
                int iyyyy = Integer.parseInt(yyyy);
                int iMM = Integer.parseInt(mM);
                int idd = Integer.parseInt(dd);
                return new GregorianCalendar(iyyyy, iMM - 1, idd, ihh, imm, iss);
            } catch (NumberFormatException e) {
                e.printStackTrace();
                return new GregorianCalendar();
                //TODO Создать вывод записи в лог
            }
        }
        return new GregorianCalendar();
    }

    /**
     * Конвертирует строку с датой из котировки в формате finam в объект класса GregorianCalendar
     * @param date Дата в формате строки yyyyMMdd
     * @return Объект класса GregorianCalendar
     */
    public static Calendar stringDateToCalendar(String date) {
        if ((date.length() == 8)) {
            String yyyy = date.substring(0, 4);
            String mM = date.substring(4, 6);
            String dd = date.substring(6, 8);
            try {
                int iyyyy = Integer.parseInt(yyyy);
                int iMM = Integer.parseInt(mM);
                int idd = Integer.parseInt(dd);
                return new GregorianCalendar(iyyyy, iMM - 1, idd);
            } catch (NumberFormatException e) {
                e.printStackTrace();
                return new GregorianCalendar();
                //TODO Создать вывод записи в лог
            }
        }
        return new GregorianCalendar();
    }


    /**
     * Извлекает дату в строчном формате yyyyMMdd из объекта класса GregorianCalendar
     * @param date Объект класса GregorianCalendar
     * @return Дата в формате строки yyyyMMdd
     */
    public static String calendarToDate(Calendar date) {
        String day = String.valueOf(date.get(Calendar.DAY_OF_MONTH));
        if (day.length() < 2) {
            day = "0" + day;
        }
        String  month = String.valueOf(date.get(Calendar.MONTH) + 1);
        if (month.length() < 2) {
            month = "0" + month;
        }
        int year = date.get(Calendar.YEAR);

        return year + month + day;
    }

    /**
     * Извлекает дату в строчном формате dd-MM-yyyy из объекта класса GregorianCalendar
     * @param date Объект класса GregorianCalendar
     * @return Дата в формате строки dd-MM-yyyy
     */
    public static String calendarToDateWithDash(Calendar date) {
        String day = String.valueOf(date.get(Calendar.DAY_OF_MONTH));
        if (day.length() < 2) {
            day = "0" + day;
        }
        String  month = String.valueOf(date.get(Calendar.MONTH) + 1);
        if (month.length() < 2) {
            month = "0" + month;
        }
        int year = date.get(Calendar.YEAR);

        return day + "-" + month + "-" + year;

    }

    /**
     * Извлекает время в строчном формате hhmmss из объекта класса GregorianCalendar
     * @param time Объект класса GregorianCalendar
     * @return Время в формате строки hhmmss
     */
    public static String calendarToTime(Calendar time) {
        String second = String.valueOf(time.get(Calendar.SECOND));
        if (second.length() < 2) {
            second = "0" + second;
        }
        String  minute = String.valueOf(time.get(Calendar.MINUTE));
        if (minute.length() < 2) {
            minute = "0" + minute;
        }
        String hour = String.valueOf(time.get(Calendar.HOUR_OF_DAY));
        if (hour.length() < 2) {
            hour = "0" + hour;
        }
        return hour + minute + second;
    }

    public static int dayOfWeek(int date) {
        LocalDate dDate = convertDate(date);
        DayOfWeek day = dDate.getDayOfWeek();
        return day.getValue();
    }

    public static LocalDate convertDate(int date) {
        String str = String.valueOf(date);
        String yyyy = str.substring(0, 4);
        String mm = str.substring(4, 6);
        String dd = str.substring(6, 8);
        int iyyyy = Integer.parseInt(yyyy);
        int imm = Integer.parseInt(mm);
        int idd = Integer.parseInt(dd);
        return LocalDate.of(iyyyy, imm, idd);
    }

    public static int daysMinusStatic (int date, int days) {
        String str = String.valueOf(date);
        String yyyy = str.substring(0, 4);
        String mm = str.substring(4, 6);
        String dd = str.substring(6, 8);
        int iyyyy = Integer.parseInt(yyyy);
        int imm = Integer.parseInt(mm);
        int idd = Integer.parseInt(dd);
        LocalDate b = LocalDate.of(iyyyy, imm, idd).minusDays(days);
        String vv = String.valueOf(b);
        yyyy = vv.substring(0, 4);
        mm = vv.substring(5, 7);
        dd = vv.substring(8, 10);
        String fullDate = (yyyy + mm + dd);
        return Integer.parseInt(fullDate);
    }

    public static int daysPlusStatic (int date, int days) {
        String str = String.valueOf(date);
        String yyyy = str.substring(0, 4);
        String mm = str.substring(4, 6);
        String dd = str.substring(6, 8);
        int iyyyy = Integer.parseInt(yyyy);
        int imm = Integer.parseInt(mm);
        int idd = Integer.parseInt(dd);
        LocalDate b = LocalDate.of(iyyyy, imm, idd).plusDays(days);
        String vv = String.valueOf(b);
        yyyy = vv.substring(0, 4);
        mm = vv.substring(5, 7);
        dd = vv.substring(8, 10);
        String fullDate = (yyyy + mm + dd);
        return Integer.parseInt(fullDate);
    }

    public static int weeksMinusStatic(int date, int weeks) {
        String str = String.valueOf(date);
        String yyyy = str.substring(0, 4);
        String mm = str.substring(4, 6);
        String dd = str.substring(6, 8);
        int iyyyy = Integer.parseInt(yyyy);
        int imm = Integer.parseInt(mm);
        int idd = Integer.parseInt(dd);
        LocalDate b = LocalDate.of(iyyyy, imm, idd).minusWeeks(weeks);
        String vv = String.valueOf(b);
        yyyy = vv.substring(0, 4);
        mm = vv.substring(5, 7);
        dd = vv.substring(8, 10);
        String fullDate = (yyyy + mm + dd);
        return Integer.parseInt(fullDate);
    }

    public static String getHoursFromInt(int time) {
        String strTime = String.valueOf(time);
        if (strTime.length() == 5) {
            return "0" + strTime.charAt(0);
        } else {
            return strTime.substring(0, 2);
        }
    }

    public static String getMinutesFromInt(int time) {
        String strTime = String.valueOf(time);
        if (strTime.length() == 5) {
            return strTime.substring(1, 3);
        } else {
            return strTime.substring(2, 4);
        }
    }

    public static int getIntTimeFromTwoStrings(String hours, String minutes) {
        if (minutes.length() < 2) {
            return Integer.parseInt(hours + "0" + minutes + "00");
        } else {
            return Integer.parseInt(hours + minutes + "00");
        }
    }

    /**
     * @return текущую дату и время в строковом формате [dd-MM-yyyy : hh:mm:ss]
     */
    public static String nowDateTimeInStringFormat() {
        Calendar now = new GregorianCalendar();
        String date = calendarToDateWithDash(now);
        String rawTime = calendarToTime(now);
        String time = rawTime.substring(0, 2) + ":" + rawTime.substring(2, 4) + ":" + rawTime.substring(4, 6);
        return "[" + date + " -- " + time + "]";
    }

    public static String getStrDateFromThreeNumbers(int year, int month, int day) {
        if (month <= 0 || month > 12 || day <= 0 || day > 31) {
            return null;
        }
        String monthStr;
        String dayStr;
        if (String.valueOf(month).length() == 1) {
            monthStr = "0" + month;
        } else {
            monthStr = String.valueOf(month);
        }

        if (String.valueOf(day).length() == 1) {
            dayStr = "0" + day;
        } else {
            dayStr = String.valueOf(day);
        }
        return year + monthStr + dayStr;
    }

    /**
     * Расчитывает сколько лет в промежутке времени
     * @param initialDate Начальная дата в формате yyyyMMdd
     * @param finishDate Конечная дата yyyyMMdd
     * @return Количество лет во временном отрезке
     */
    public static double getPartOfYear(String initialDate, String finishDate) {
        long date1 = stringDateToCalendar(initialDate).getTimeInMillis();
        long date2 = stringDateToCalendar(finishDate).getTimeInMillis();
        return ((double) (date2 - date1) / 86400000 / 365);
    }

    /**
     * Расчитывает сколько месяцев в промежутке времени
     * @param initialDate Начальная дата в формате yyyyMMdd
     * @param finishDate Конечная дата yyyyMMdd
     * @return Количество месяцев во временном отрезке
     */
    public static double getPartOfMonth(String initialDate, String finishDate) {
        long date1 = stringDateToCalendar(initialDate).getTimeInMillis();
        long date2 = stringDateToCalendar(finishDate).getTimeInMillis();
        return ((double) (date2 - date1) / 86400000 / 30);
    }

    /**
     * Вывести строку формата HH:mm:ss
     * @param timeInMillis отрезок времени в миллисекундах
     * @return строку формата HH:mm:ss
     */
    public static String getDurationString(long timeInMillis) {
        Duration duration = Duration.ofMillis(timeInMillis);
        String hours = String.valueOf(duration.toHoursPart()).length() == 1 ? "0" + duration.toHoursPart() :
                String.valueOf(duration.toHoursPart());
        String minutes = String.valueOf(duration.toMinutesPart()).length() == 1 ? "0" + duration.toMinutesPart() :
                String.valueOf(duration.toMinutesPart());
        String seconds = String.valueOf(duration.toSecondsPart()).length() == 1 ? "0" + duration.toSecondsPart() :
                String.valueOf(duration.toSecondsPart());
        return hours + ":" + minutes + ":" + seconds;
    }

    public static Calendar getStartDateOfPosition(Position position) {
        String date = String.valueOf(position.getSecurity().getDates()[position.getInitialBar()]);
        String time = String.valueOf(position.getSecurity().getTimes()[position.getInitialBar()]);
        return twoStringsToCalendar(date, time);
    }

    /**
     * Выводит форматированную строку даты и времени
     * @param dateTime объект интерфейса Calendar
     * @return Отформатированную строку даты и времени
     */
    public static String getFormattedDateTime(Calendar dateTime) {
        return DateFormatUtils.format(dateTime, "dd.MM.yyyy HH:mm:ss");
    }


}






