package storage;

import model.Priority;
import model.Status;
import model.Task;
import exceptions.StorageException;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * A file-based implementation of TaskStorage, persisting tasks as
 * plain CSV (comma-separated values) text.
 *
 * CSV format per line:
 * id,title,description,priority,deadline,status,dateCreated,dateStarted,dateCompleted
 *
 * dateStarted and dateCompleted may be the literal string "NULL" if
 * the task has not yet been started/completed. Commas within
 * title/description are escaped by replacing them prior to writing
 * (see escapeCommas/unescapeCommas) to keep the format simple and
 * dependency-free, as opposed to implementing full CSV quoting rules.
 */
public class FileManager implements TaskStorage {

  private static final String DELIMITER = ",";
  private static final String NULL_MARKER = "NULL";
  // Simple escape strategy: commas inside text fields are replaced
  // with a placeholder before writing, and restored after reading.
  // This avoids ambiguity between "a comma that separates fields"
  // and "a comma that is part of the actual text" without needing
  // a full CSV-quoting parser.
  private static final String COMMA_PLACEHOLDER = "&#44;";

  private final String filePath;

  public FileManager(String filePath) {
    this.filePath = filePath;
  }

  @Override
  public void saveTasks(List<Task> tasks) throws StorageException {
    try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
      for (Task task : tasks) {
        writer.write(taskToCsvLine(task));
        writer.newLine();
      }
    } catch (IOException e) {
      throw new StorageException("Failed to save tasks to file: " + filePath, e);
    }
  }

  @Override
  public List<Task> loadTasks() throws StorageException {
    List<Task> tasks = new ArrayList<>();
    Path path = Path.of(filePath);

    if (!Files.exists(path)) {
      // No file yet is not an error — it just means there is
      // nothing saved, so we return an empty list (per the
      // interface's documented behavior).
      return tasks;
    }

    try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
      String line;
      while ((line = reader.readLine()) != null) {
        if (!line.isBlank()) {
          tasks.add(csvLineToTask(line));
        }
      }
    } catch (IOException e) {
      throw new StorageException("Failed to load tasks from file: " + filePath, e);
    }

    return tasks;
  }

  /**
   * Converts a Task into a single CSV line for writing.
   */
  private String taskToCsvLine(Task task) {
    String dateStartedStr = (task.getDateStarted() == null)
        ? NULL_MARKER
        : task.getDateStarted().toString();
    String dateCompletedStr = (task.getDateCompleted() == null)
        ? NULL_MARKER
        : task.getDateCompleted().toString();

    return String.join(DELIMITER,
        String.valueOf(task.getId()),
        escapeCommas(task.getTitle()),
        escapeCommas(task.getDescription() == null ? "" : task.getDescription()),
        task.getPriority().name(),
        task.getDeadline().toString(),
        task.getStatus().name(),
        task.getDateCreated().toString(),
        dateStartedStr,
        dateCompletedStr);
  }

  /**
   * Parses a single CSV line back into a Task object.
   *
   * @throws StorageException if the line is malformed (wrong number
   *                          of fields, unparseable date/enum value)
   */
  private Task csvLineToTask(String line) throws StorageException {
    String[] fields = line.split(DELIMITER, -1); // -1 keeps trailing empty fields

    if (fields.length != 9) {
      throw new StorageException(
          "Malformed line in task file (expected 9 fields, found " + fields.length + "): " + line);
    }

    try {
      int id = Integer.parseInt(fields[0]);
      String title = unescapeCommas(fields[1]);
      String description = unescapeCommas(fields[2]);
      Priority priority = Priority.valueOf(fields[3]);
      LocalDate deadline = LocalDate.parse(fields[4]);
      Status status = Status.valueOf(fields[5]);
      // dateCreated is stored in the file but not needed here because
      // restoreLifecycle() only carries the fields that vary across a
      // task's lifecycle (status, dateStarted, dateCompleted); dateCreated
      // was already stamped correctly by the constructor below. We
      // therefore avoid an unused local-variable warning by not
      // assigning it.
      LocalDate dateStarted = fields[7].equals(NULL_MARKER) ? null : LocalDate.parse(fields[7]);
      LocalDate dateCompleted = fields[8].equals(NULL_MARKER) ? null : LocalDate.parse(fields[8]);

      Task task = new Task(id, title, description, priority, deadline);
      // Restore status, dateStarted, and dateCompleted exactly as
      // persisted, bypassing markStarted()/markCompleted() (which
      // would overwrite them with today's date rather than the
      // originally saved dates).
      task.restoreLifecycle(status, dateStarted, dateCompleted);

      return task;
    } catch (IllegalArgumentException e) {
      // Catches NumberFormatException, DateTimeParseException,
      // and enum valueOf() failures — all are subclasses of
      // IllegalArgumentException, so one catch block cleanly
      // covers every "malformed field" case for this line.
      throw new StorageException("Malformed field in task file line: " + line, e);
    }
  }

  private String escapeCommas(String text) {
    return text.replace(",", COMMA_PLACEHOLDER);
  }

  private String unescapeCommas(String text) {
    return text.replace(COMMA_PLACEHOLDER, ",");
  }
}