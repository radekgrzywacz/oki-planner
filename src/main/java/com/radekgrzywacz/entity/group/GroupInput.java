package com.radekgrzywacz.entity.group;

import com.radekgrzywacz.entity.AvailabilityType;
import com.radekgrzywacz.entity.TimeWindow;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class GroupInput {
  private Group group;
  private List<TimeWindow> declaredGroupAvailability;
  private AvailabilityType availabilityType;
}
