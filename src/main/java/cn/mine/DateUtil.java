package cn.mine;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;

import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.Calendar;
import java.util.Date;
import java.util.Objects;

/**
 * @author LYH
 */
public class DateUtil extends DateUtils {

    /**
     * 获取YYYY格式
     */
    public static String getYear() {
        return formatDate(new Date(), "yyyy");
    }


    /**
     * 获取YYYY格式
     */
    public static String getMonth(Date date) {
        return formatDate(date, "MM");
    }

    public static String getQuarter(Date date) {
        String quarter;
        Integer month = Integer.valueOf(getMonth(date));
        if (month >= 1 && month <= 3) {
            quarter = "01";
        } else if (month >= 4 && month <= 6) {
            quarter = "02";
        } else if (month >= 7 && month <= 9) {
            quarter = "03";
        } else {
            quarter = "04";
        }
        return quarter;

    }

    public static String getWeekOfYear(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setFirstDayOfWeek(Calendar.MONDAY);
        calendar.setTime(date);
        int year = calendar.get(Calendar.YEAR);
        int weekOfYear = calendar.get(Calendar.WEEK_OF_YEAR);
        if (weekOfYear < 10) {
            return year + "0" + calendar.get(Calendar.WEEK_OF_YEAR);
        }
        return year + String.valueOf(calendar.get(Calendar.WEEK_OF_YEAR));
    }

    /**
     * 获取YYYY格式
     */
    public static String getYear(Date date) {
        return formatDate(date, "yyyy");
    }

    /**
     * 获取YYYY-MM-DD格式
     */
    public static String getDay() {
        return formatDate(new Date(), "yyyy-MM-dd");
    }

    /**
     * 获取YYYY-MM-DD格式
     */
    public static String getMonths() {
        return formatDate(new Date(), "yyyyMM");
    }

    public static String getMonths(Date date) {
        return formatDate(date, "yyyyMM");
    }

    /**
     * 获取YYYY-MM-DD格式
     */
    public static String getDay(Date date) {
        return formatDate(date, "yyyy-MM-dd");
    }

    /**
     * 获取YYYYMMDD格式
     */
    public static String getDays() {
        return formatDate(new Date(), "yyyyMMdd");
    }

    /**
     * 获取YYYYMMDD格式
     */
    public static String getDays(Date date) {
        return formatDate(date, "yyyyMMdd");
    }

    /**
     * 获取YYYY-MM-DD HH:mm:ss格式
     */
    public static String getTime() {
        return formatDate(new Date(), "yyyy-MM-dd HH:mm:ss");
    }

    /**
     * 获取YYYY-MM-DD HH:mm:ss.SSS格式
     */
    public static String getMsTime() {
        return formatDate(new Date(), "yyyy-MM-dd HH:mm:ss.SSS");
    }

    /**
     * 获取YYYYMMDDHHmmss格式
     */
    public static String getAllTime() {
        return formatDate(new Date(), "yyyyMMddHHmmss");
    }

    /**
     * 获取YYYYMMDDHHmmssSSS格式
     */
    public static String getAllMillisTime() {
        return formatDate(new Date(), "yyyyMMddHHmmssSSS");
    }

    /**
     * 获取YYYY-MM-DD HH:mm:ss格式
     */
    public static String getTime(Date date) {
        return formatDate(date, "yyyy-MM-dd HH:mm:ss");
    }

    public static String formatDate(Date date, String pattern) {
        String formatDate = null;
        if (StringUtils.isNotBlank(pattern)) {
            formatDate = DateFormatUtils.format(date, pattern);
        } else {
            formatDate = DateFormatUtils.format(date, "yyyy-MM-dd");
        }
        return formatDate;
    }

    /**
     * 日期比较，（如果s>=e 返回true 否则返回false)
     */
    public static boolean compareDate(String s, String e) {
        if (parseDate(s) == null || parseDate(e) == null) {
            return false;
        }
        return parseDate(s).getTime() >= parseDate(e).getTime();
    }

    /**
     * 日期比较，（如果s>=e 返回true 否则返回false)
     */
    public static boolean compareDateTime(String s, String e) {
        if (parseTime(s) == null || parseTime(e) == null) {
            return false;
        }
        return parseTime(s).getTime() >= parseTime(e).getTime();
    }

    /**
     * 格式化日期
     */
    public static Date parseDate(String date) {
        return parse(date, "yyyy-MM-dd");
    }

    /**
     * 格式化日期 yyyy-MM-dd HH:mm
     */
    public static Date parseTimeMinutes(String date) {
        return parse(date, "yyyy-MM-dd HH:mm");
    }

    /**
     * 格式化日期 yyyy-MM-dd HH:mm:ss
     */
    public static Date parseTime(String date) {
        return parse(date, "yyyy-MM-dd HH:mm:ss");
    }

    /**
     * 格式化日期
     */
    public static Date parse(String date, String pattern) {
        try {
            return DateUtils.parseDate(date, pattern);
        } catch (ParseException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 格式化日期
     */
    public static String format(Date date, String pattern) {
        return DateFormatUtils.format(date, pattern);
    }

    /**
     * 把日期转换为Timestamp
     */
    public static Timestamp format(Date date) {
        return new Timestamp(date.getTime());
    }

    /**
     * 校验日期是否合法
     */
    public static boolean isValidDate(String s) {
        return parse(s, "yyyy-MM-dd HH:mm:ss") != null;
    }

    /**
     * 校验日期是否合法
     */
    public static boolean isValidDate(String s, String pattern) {
        return parse(s, pattern) != null;
    }

    /**
     * 时间相减得到年数
     *
     * @param startTime
     * @param endTime
     * @return
     */
    public static int getDiffYear(String startTime, String endTime) {
        DateFormat fmt = new SimpleDateFormat("yyyy-MM-dd");
        try {
            int years = (int) (((fmt.parse(endTime).getTime() - fmt.parse(
                    startTime).getTime()) / (1000 * 60 * 60 * 24)) / 365);
            return years;
        } catch (Exception e) {
            // 如果throw java.text.ParseException或者NullPointerException，就说明格式不对
            return 0;
        }
    }


    /**
     * 得到n天之后的日期
     */
    public static String getAfterDayDate(String days) {
        int daysInt = Integer.parseInt(days);
        // java.util包
        Calendar canlendar = Calendar.getInstance();
        // 日期减 如果不够减会将月变动
        canlendar.add(Calendar.DATE, daysInt);
        Date date = canlendar.getTime();
        SimpleDateFormat sdfd = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String dateStr = sdfd.format(date);
        return dateStr;
    }

    /**
     * 得到n天之后是周几
     */
    public static String getAfterDayWeek(String days) {
        int daysInt = Integer.parseInt(days);
        // java.util包
        Calendar canlendar = Calendar.getInstance();
        // 日期减 如果不够减会将月变动
        canlendar.add(Calendar.DATE, daysInt);
        Date date = canlendar.getTime();

        SimpleDateFormat sdf = new SimpleDateFormat("E");
        String dateStr = sdf.format(date);

        return dateStr;
    }

    /**
     * 比较开始时间和结束时间大小
     *
     * @param start 比较开始时间
     * @param end   比较结束时间
     * @return true则end大，false则start小
     */
    public static boolean compareTo(LocalDateTime start, LocalDateTime end) {
        return subtractToMillis(start, end) > 0;
    }

    /**
     * 获取两个时间毫秒差值
     *
     * @param minuend 被减数时间
     * @param minu    减数时间
     * @return 返回相差毫秒值
     */
    public static Long subtractToMillis(LocalDateTime minu, LocalDateTime minuend) {
        Duration duration = Duration.between(minu, minuend);
        return duration.toMillis();
    }

    /**
     * 获取两个时间分差值
     *
     * @param minuend 被减数时间
     * @param minu    减数时间
     * @return 返回相差毫秒值
     */
    public static Long subtractToMinutes(LocalDateTime minu, LocalDateTime minuend) {
        Duration duration = Duration.between(minu, minuend);
        return duration.toMinutes();
    }

    /**
     * 时间差获取天
     *
     * @param minuend 被减数时间
     * @param minu    减数时间
     * @return 返回相差天数
     */
    public static Long subtractToDays(LocalDateTime minu, LocalDateTime minuend) {
        Duration duration = Duration.between(minu, minuend);
        return duration.toDays();
    }

    /**
     * 根据秒时刻值与时区返回LocalDateTime
     *
     * @param second 时间戳，精确到秒
     * @param zone   时区值（东加西减）
     * @return 返回时间
     */
    public static LocalDateTime epochSecond(int second, int zone) {
        return LocalDateTime.ofEpochSecond(second, 0, ZoneOffset.ofHours(zone));
    }

    /**
     * 根据时间戳生成LocalDateTime
     *
     * @param timestamp
     * @return
     */
    public static LocalDateTime getDateTimeOfTimestamp(long timestamp) {
        Instant instant = Instant.ofEpochMilli(timestamp);
        ZoneId zone = ZoneId.systemDefault();
        return LocalDateTime.ofInstant(instant, zone);
    }

    /**
     * 获取某一时区毫秒时间戳
     *
     * @param localDateTime 日期
     * @param zone          时区，东加西减，如东八区“+8”
     * @return
     */
    public static Long toEpochMilli(LocalDateTime localDateTime, String zone) {
        return localDateTime.toInstant(ZoneOffset.of(zone)).toEpochMilli();
    }

    /**
     * 获取东8区毫秒时间戳
     *
     * @param localDateTime 日期
     * @return
     */
    public static Long toEpochMilliZone8(LocalDateTime localDateTime) {
        if (localDateTime == null) {
            return null;
        }
        return localDateTime.toInstant(ZoneOffset.of("+8")).toEpochMilli();
    }


    /**
     * 判断某个时间是否在区间内
     *
     * @param params
     * @param start
     * @param end
     * @return
     */
    public static boolean between(LocalDateTime params, LocalDateTime start, LocalDateTime end) {
        if (params == null) {
            return false;
        }

        if (start == null && end == null) {
            return false;
        }

        if (start == null) {
            return params.compareTo(end) < 0;
        }

        if (end == null) {
            return params.compareTo(start) > 0;
        }

        return params.compareTo(start) > 0 && params.compareTo(end) < 0;
    }

    /**
     * 字符日期格式转化为LocalDateTime格式 自定义formater必须到HH
     *
     * @param date
     * @param formatter
     * @return
     */
    public static LocalDateTime parseToLocalDateTime(String date, DateTimeFormatter formatter) {
        if (date == null) {
            return null;
        }
        if (formatter == null) {
            formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        }
        return LocalDateTime.parse(date, formatter);
    }

    /**
     * 格式化时间
     *
     * @param localDateTime
     * @param formatter
     * @return
     */
    public static String formateLocalDate(LocalDateTime localDateTime, DateTimeFormatter formatter) {
        if (localDateTime == null) {
            return null;
        }
        if (formatter == null) {
            formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        }
        return formatter.format(localDateTime);
    }

    /**
     * 格式化时间
     *
     * @param localDate
     * @param formatter
     * @return
     */
    public static String formatLocalDate(LocalDate localDate, DateTimeFormatter formatter) {
        if (localDate == null) {
            return null;
        }
        if (formatter == null) {
            formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        }
        return formatter.format(localDate);
    }

    /**
     * 比较两个日期是否同一天
     *
     * @param d1
     * @param d2
     * @return
     */
    public static boolean isSameDay(LocalDateTime d1, LocalDateTime d2) {
        if (d1 == null || d2 == null) {
            return false;
        }
        int compare = d1.truncatedTo(ChronoUnit.DAYS).compareTo(d2.truncatedTo(ChronoUnit.DAYS));
        if (compare == 0) {
            return true;
        }
        return false;
    }

    /**
     * 将LocalDateTime转换为Date
     *
     * @param localDateTime
     * @return
     */
    public static Date parseLocalDateTimeToDate(LocalDateTime localDateTime) {
        ZoneId zoneId = ZoneId.systemDefault();
        ZonedDateTime zdt = localDateTime.atZone(zoneId);
        return Date.from(zdt.toInstant());
    }

    /**
     * 获取当前日期的最早的时间 00:00:00
     *
     * @param currentDateTime
     * @return
     */
    public static String getDailyMinTime(LocalDateTime currentDateTime) {
        return formateLocalDate(LocalDateTime.of(currentDateTime.toLocalDate(), LocalTime.MIN), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    /**
     * 获取当前日期的最晚的时间 23：59：59
     *
     * @param currentDateTime
     * @return
     */
    public static String getDailyMaxTime(LocalDateTime currentDateTime) {
        return formateLocalDate(LocalDateTime.of(currentDateTime.toLocalDate(), LocalTime.MAX), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    /**
     * 获取某月的开始日期
     *
     * @param offset 0本月，1下个月，-1上个月，依次类推
     * @return
     */
    public static LocalDateTime monthStart(int offset) {
        return LocalDateTime.now().plusMonths(offset).with(TemporalAdjusters.firstDayOfMonth());
    }

    /**
     * <li>功能描述：时间相减得到天数
     */
    public static Integer getHowManyDays(Date startDate) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        Date beginDate = new Date();
        format.format(beginDate);
        format.format(startDate);
        long day = (beginDate.getTime() - startDate.getTime()) / (24 * 60 * 60 * 1000);
        if (day <= 0) {
            day = 1;
        }
        return Math.toIntExact(day);
    }

    @SuppressWarnings("all")
    public static String yyyyMMddHHmmssToyyyyMMddHHmm(String yyyyMMddHHmmss) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            SimpleDateFormat newSdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            Date date = sdf.parse(yyyyMMddHHmmss);
            return newSdf.format(date);
        } catch (Exception e) {
            return yyyyMMddHHmmss;
        }
    }


    @SuppressWarnings("all")
    public static String formatToyyyyMMddHHmmss(Date startTime) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return simpleDateFormat.format(startTime);
    }

    public static boolean dateIsEquals(Date date, Date date2) {
        if (Objects.isNull(date) || Objects.isNull(date2)) {
            return false;
        }
        if (date.getYear() != date2.getYear()) {
            return false;
        }
        if (date.getMonth() != date2.getMonth()) {
            return false;
        }
        if (date.getDate() != date2.getDate()) {
            return false;
        }
        return true;
    }

    public static Long getDistanceOfTwoDate(Date before, Date after) {
        long beforeTime = before.getTime();
        long afterTime = after.getTime();
        return (afterTime - beforeTime) / (1000 * 60 * 60 * 24);
    }

    public static LocalDateTime stringToLocalDateTime(String localDateTime){
        String format  = "yyyy-MM-dd HH:mm:ss";
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(format);
        return LocalDateTime.parse(localDateTime,dateTimeFormatter);
    }

    public static Long subtractToSeconds(LocalDateTime minu, LocalDateTime minuend) {
        Duration duration = Duration.between(minu, minuend);
        return duration.getSeconds();
    }

}
