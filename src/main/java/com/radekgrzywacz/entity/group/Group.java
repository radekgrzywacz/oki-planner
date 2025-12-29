package com.radekgrzywacz.entity.group;

import com.radekgrzywacz.config.PlanningDefaults;
import com.radekgrzywacz.entity.AvailabilityType;
import com.radekgrzywacz.entity.Student;
import com.radekgrzywacz.entity.TimeWindow;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Getter
@Setter
@ToString
public class Group {
  private static final AtomicInteger ID_GEN = new AtomicInteger();
  private int id;
  private String name;
  private List<Student> students;
  private Integer lessonDuration;
  private AvailabilityType availabilityType;

  public Group() {
    this.id = ID_GEN.incrementAndGet();
    this.students = new ArrayList<>();
    this.lessonDuration = PlanningDefaults.LESSON_DURATION;
  }
}
