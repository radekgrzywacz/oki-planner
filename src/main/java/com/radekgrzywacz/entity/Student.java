package com.radekgrzywacz.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Getter
@Setter
@ToString
public class Student {
  private static final AtomicInteger ID_GEN = new AtomicInteger();
  private int id;
  private String firstName;
  private String lastName;
  private List<TimeWindow> timeWindows;
  private List<String> comments;

  public Student() {
    this.id = ID_GEN.incrementAndGet();
    this.timeWindows = new ArrayList<>();
    this.comments = new ArrayList<>();
  }

  public static void normalizeStudentAvailability(Student student) {

    if (!student.getTimeWindows().isEmpty()) {
      return;
    }

    for (Day day : Day.values()) {
      student.getTimeWindows().add(
          TimeWindow.fullDay(day)
      );
    }
  }

}
