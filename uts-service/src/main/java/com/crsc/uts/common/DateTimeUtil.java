package com.crsc.uts.common;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Random;

/**
 * @author chenliangming
 * @description 日期时间工具类
 */
public class DateTimeUtil {

    // 1秒
    public static final long SECOND = 1000L;

    // 1分钟
    public static final long MINUTE = SECOND * 60;

    // 1小时
    public static final long HOUR = MINUTE * 60;

    // 1天
    public static final long DAY = HOUR * 24;

    public static String date_yyyyMMdd(long timeStamp) {
        SimpleDateFormat df = new SimpleDateFormat("yyyyMMdd");
        return df.format(new Date(timeStamp));
    }

    public static String dateTime(long timeStamp) {
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        return df.format(new Date(timeStamp));
    }

    public static String dayTimeBegin(long timeStamp) {
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd 00:00:00");
        return df.format(new Date(timeStamp));
    }

    public static String dayTimeEnd(long timeStamp) {
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd 23:59:59");
        return df.format(new Date(timeStamp));
    }

    public static String dateTime_s(long timeStamp) {
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return df.format(new Date(timeStamp));
    }
    public static String dateTime_s_now() {
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return df.format(new Date(System.currentTimeMillis()));
    }

    public static String date_yyyyMMddHHmmss(long timeStamp) {
        SimpleDateFormat df = new SimpleDateFormat("yyyyMMddHHmmss");
        return df.format(new Date(timeStamp));
    }

    public static String dateTime_S(long timeStamp) {
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        return df.format(new Date(timeStamp));
    }

    public static String dateTime(long timestamp, String pattern) {
        SimpleDateFormat df = new SimpleDateFormat(pattern);
        return df.format(new Date(timestamp));
    }

    public static int getHour(Date date) {
        if (date == null) {
            return -1;
        }
        LocalDateTime localDateTime = date.toInstant() // 将Date转换为Instant
                .atZone(ZoneId.systemDefault()) // 转换为系统默认时区的ZonedDateTime
                .toLocalDateTime(); // 转换为LocalDateTime
        int hour = localDateTime.getHour(); // 获取小时数（24小时制）
        return hour;
    }

    public static void main(String[] args) {
        System.out.println(date_yyyyMMdd(System.currentTimeMillis()));
        System.out.println(dayTimeBegin(System.currentTimeMillis()));
        System.out.println(dayTimeEnd(System.currentTimeMillis()));
        System.out.println(getHour(new Date()));
    }
}
