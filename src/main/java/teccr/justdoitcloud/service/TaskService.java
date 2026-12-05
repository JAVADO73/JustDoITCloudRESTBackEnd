
package teccr.justdoitcloud.service;

import org.springframework.stereotype.Service;
import teccr.justdoitcloud.data.Task;
import teccr.justdoitcloud.data.User;
import teccr.justdoitcloud.repository.TaskRepository;
import teccr.justdoitcloud.service.external.taskgenerator.TaskGenerator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskGenerator taskGenerator;

    public TaskService(TaskRepository taskRepository,
                       TaskGenerator taskGenerator) {
        this.taskRepository = taskRepository;
        this.taskGenerator = taskGenerator;
    }

    public List<Task> getTasksForUser(User user) {
        return taskRepository.findByUserId(user.getId());
    }

    public Task addTaskToUser(User user, Task task) {
        task.setUserId(user.getId());
        task.setCreatedAt(LocalDateTime.now());
        return taskRepository.save(task);
    }

    public Task autogenerateTaskForUser(User user) {
        Task task = taskGenerator.generateTask();

        if (task == null) {
            throw new RuntimeException(
                    "No se pudo generar la tarea automáticamente");
        }

        task.setUserId(user.getId());
        task.setCreatedAt(LocalDateTime.now());

        return taskRepository.save(task);
    }

    // Consultar una tarea verificando su propietario
    public Optional<Task> getTaskById(Long id, Long userId) {

        if (id == null || id <= 0 || userId == null || userId <= 0) {
            return Optional.empty();
        }

        return taskRepository.findByIdAndUserId(id, userId);
    }

    // Actualizar una tarea solamente si pertenece al usuario
    public Optional<Task> updateTaskFields(
            Long id, Long userId, Task updatedTask) {

        Optional<Task> taskOpt =
                taskRepository.findByIdAndUserId(id, userId);

        if (taskOpt.isEmpty()) {
            return Optional.empty();
        }

        Task existingTask = taskOpt.get();

        if (updatedTask.getDescription() != null
                && !updatedTask.getDescription().trim().isEmpty()) {

            existingTask.setDescription(
                    updatedTask.getDescription().trim());
        }

        if (updatedTask.getStatus() != null) {
            existingTask.setStatus(updatedTask.getStatus());
        }

        return Optional.of(taskRepository.save(existingTask));
    }

    // Eliminar una tarea solamente si pertenece al usuario
    public boolean deleteTaskById(Long id, Long userId) {

        Optional<Task> taskOpt =
                taskRepository.findByIdAndUserId(id, userId);

        if (taskOpt.isEmpty()) {
            return false;
        }

        taskRepository.deleteById(id);
        return true;
    }
}
