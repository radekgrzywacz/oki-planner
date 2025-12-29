package com.radekgrzywacz.io;

import com.radekgrzywacz.entity.AvailabilityType;
import com.radekgrzywacz.entity.Day;
import com.radekgrzywacz.entity.group.Group;
import com.radekgrzywacz.entity.Student;
import com.radekgrzywacz.entity.TimeWindow;
import com.radekgrzywacz.entity.group.GroupInput;
import com.radekgrzywacz.utils.TimeUtil;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.EncryptedDocumentException;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Getter
@Setter
public class XlsInput {
  private File file;
  private Workbook workbook;

  private static final int FIRST_DATA_ROW = 1;
  private static final int LAST_DATA_ROW = 13;
  private static final int NAME_COL = 1;
  private static final int COMMENT_COL = 9;
  private static final int FIRST_DAY_COL = 3;
  private static final int LAST_DAY_COL = 7;
  private static final String TEMPLATE_SHEET_NAME = "WZÓR";


  public XlsInput(File file) {
    try {
      this.file = file;
      this.workbook = WorkbookFactory.create(file);
    } catch (IOException | EncryptedDocumentException e) {
      log.error(e.getMessage());
    }
    log.info("Reading file " + file.getAbsolutePath() + ". Size: " + workbook.getNumberOfSheets() + " Sheets");
  }

  public List<GroupInput> readGroups() {
    List<GroupInput> groups = new ArrayList<>();
    for (Sheet sheet : workbook) {
      if (isTemplateGroup(sheet)) continue;

      GroupInput group = readGroup(sheet);
      groups.add(group);
    }
    try {
      workbook.close();
    } catch (IOException e) {
      log.error(e.getMessage());
    }
    return groups;
  }

  private boolean isTemplateGroup(Sheet sheet) {
    return sheet.getSheetName().equals(TEMPLATE_SHEET_NAME);
  }

  private GroupInput readGroup(Sheet sheet) {
    Group group = new Group();
    group.setName(sheet.getSheetName());

    GroupInput input = new GroupInput();
    input.setGroup(group);
    input.setAvailabilityType(AvailabilityType.STUDENT);

    if (isGroupAvailabilitySheet(sheet)) {
      input.setAvailabilityType(AvailabilityType.GROUP);
      input.setDeclaredGroupAvailability(
          readGroupAvailability(sheet)
      );
    }

    readStudents(sheet, group, input.getAvailabilityType());
    return input;
  }

  private List<TimeWindow> readGroupAvailability(Sheet sheet) {
    List<TimeWindow> windows = new ArrayList<>();

    Row header = sheet.getRow(FIRST_DATA_ROW);
    for (int i = FIRST_DAY_COL; i <= LAST_DAY_COL; i++) {
      String cell = getCellString(header, i);
      if (cell.isEmpty()) continue;

      int[] range = TimeUtil.parseRange(cell);

      windows.add(
          TimeWindow.builder()
              .day(Day.values()[i - FIRST_DAY_COL])
              .start(range[0])
              .end(range[1])
              .build()
      );
    }
    return windows;
  }

  private void readStudents(Sheet sheet, Group group, AvailabilityType availabilityType) {
    for (Row row : sheet) {
      if (row.getRowNum() < FIRST_DATA_ROW || row.getRowNum() > LAST_DATA_ROW) continue;
      try {
        Student student = readStudent(row, group, availabilityType);
        if (student != null) {
          group.getStudents().add(student);
        }
      } catch (NullPointerException | ArrayIndexOutOfBoundsException | IllegalStateException | IllegalArgumentException e) {
        log.error(
            "Error in sheet={}, row={}",
            sheet.getSheetName(),
            row.getRowNum(),
            e
        );
      }
    }
  }

  private Student readStudent(Row row, Group group, AvailabilityType availabilityType) {
    String name = getCellString(row, NAME_COL);
    if (name.isEmpty()) {
      return null;
    }

    Student student = new Student();
    String[] parts = name.trim().split("\\s+", 2);
    student.setFirstName(parts[0]);
    student.setLastName(parts.length > 1 ? parts[1] : "");

    if (availabilityType != AvailabilityType.GROUP) {
      readStudentAvailability(row, student);
      Student.normalizeStudentAvailability(student);
    }

    String comments = getCellString(row, COMMENT_COL);
    if (!comments.isEmpty()) {
      student.getComments().add(comments);
    }

    return student;
  }

  private void readStudentAvailability(Row row, Student student) {
    for (int i = FIRST_DAY_COL; i  <= LAST_DAY_COL; i++) {
      String cell = getCellString(row, i);
      if (cell.isEmpty()) {
        continue;
      }
      int[] range = TimeUtil.parseRange(cell);
      TimeWindow timeWindow = TimeWindow.builder()
          .day(Day.values()[i - FIRST_DAY_COL])
          .start(range[0])
          .end(range[1])
          .build();
      student.getTimeWindows().add(timeWindow);
    }
  }

  private String getCellString(Row row, int idx) {
    if (row == null || row.getCell(idx) == null) return "";
    return row.getCell(idx).toString().trim();
  }

  private boolean isGroupAvailabilitySheet(Sheet sheet) {
    Row header = sheet.getRow(1);
    if (header == null) return false;
    for (int i = FIRST_DAY_COL; i <= LAST_DAY_COL; i++) {
      String cell = getCellString(header, i);
      if (!cell.isEmpty()) {
        return true;
      }
    }
    return false;
  }
}
