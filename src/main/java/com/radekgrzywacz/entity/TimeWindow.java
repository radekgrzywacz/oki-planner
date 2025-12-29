package com.radekgrzywacz.entity;

import com.radekgrzywacz.config.AvailabilityDefaults;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@Builder
@ToString
public class TimeWindow {
  private Day day;
  private Integer start;
  private Integer end;

  public static TimeWindow fullDay(Day day) {
    return TimeWindow.builder()
        .day(day)
        .start(AvailabilityDefaults.DAY_START)
        .end(AvailabilityDefaults.DAY_END)
        .build();
  }
}
