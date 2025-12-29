package com.radekgrzywacz.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TimeUtil {

  private static final Pattern TIME_PATTERN =
      Pattern.compile("(\\d{1,2})[:.;](\\d{2})");

  private TimeUtil() {}

  public static int toMinutes(String value) {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException("Empty time value");
    }

    Matcher matcher = TIME_PATTERN.matcher(value.trim());
    if (!matcher.find()) {
      throw new IllegalArgumentException("Invalid time format: " + value);
    }

    int hour = Integer.parseInt(matcher.group(1));
    int minute = Integer.parseInt(matcher.group(2));

    if (hour < 0 || hour > 23 || minute < 0 || minute > 59) {
      throw new IllegalArgumentException("Invalid time value: " + value);
    }

    return hour * 60 + minute;
  }

  public static int[] parseRange(String value) {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException("Empty time range");
    }

    String[] parts = value
        .replace("–", "-")
        .replace("—", "-")
        .split("-");

    if (parts.length != 2) {
      throw new IllegalArgumentException("Invalid time range: " + value);
    }

    int start = toMinutes(parts[0]);
    int end   = toMinutes(parts[1]);

    if (end <= start) {
      throw new IllegalArgumentException("End before start: " + value);
    }

    return new int[]{start, end};
  }
}
