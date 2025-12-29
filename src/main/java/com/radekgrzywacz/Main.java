package com.radekgrzywacz;

import com.radekgrzywacz.entity.group.Group;
import com.radekgrzywacz.entity.group.GroupInput;
import com.radekgrzywacz.io.XlsInput;

import java.io.File;
import java.util.List;

public class Main {
  public static void main(String[] args) {
    File file = new File("src/main/resources/plan.xlsx");
    XlsInput xlsInput = new XlsInput(file);
    List<GroupInput> groups = xlsInput.readGroups();
    for (GroupInput group : groups) {
      System.out.println(group.getGroup());
    }
  }
}