package storage;

import model.Task;
import exceptions.StorageException;

import java.util.List;

/**
 * Defines the contract for persisting and retrieving Task data,
 * independent of the underlying storage mechanism.
 *
 * This abstraction allows ToDoNova's storage mechanism to be swapped
 * (e.g., file-based today, database-backed in the future) without
 * requiring any change to the code that consumes storage — only a
 * new class implementing this interface would need to be written,
 * and Main.java would construct that implementation instead.
 */
public interface TaskStorage {

  /**
   * Persists the given list of tasks to storage, fully replacing
   * whatever was previously saved.
   *
   * @param tasks the tasks to save
   * @throws StorageException if the save operation fails
   */
  void saveTasks(List<Task> tasks) throws StorageException;

  /**
   * Loads and returns the list of previously saved tasks.
   *
   * @return the loaded tasks (an empty list if nothing was saved yet)
   * @throws StorageException if the load operation fails
   */
  List<Task> loadTasks() throws StorageException;
}