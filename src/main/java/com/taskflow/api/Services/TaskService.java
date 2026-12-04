package com.taskflow.api.Services;

import com.taskflow.api.dto.TaskRequestDTO;
import com.taskflow.api.dto.TaskResponseDTO;
import com.taskflow.api.exception.ResourceNotFoundException;
import com.taskflow.api.model.Task;
import com.taskflow.api.repository.TaskRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    @Value("${taskflow.max-tasks:50}")
    private int maxTasks;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @PostConstruct
    public void init() {
        if (taskRepository.count() == 0) {
            createTask(new TaskRequestDTO("Configurar Spring Boot", "Inicializar estructura de TaskFlow API"));
            createTask(new TaskRequestDTO("Estudiar IoC y Beans", "Comprender la inyección de dependencias"));
        }
    }

    @Transactional(readOnly = true)
    public List<TaskResponseDTO> getAllTasks() {
        return getAllTasks(null, null);
    }

    @Transactional(readOnly = true)
    public List<TaskResponseDTO> getAllTasks(Boolean completed, String title) {
        boolean hasCompleted = completed != null;
        boolean hasTitle = title != null && !title.isBlank();

        if (hasCompleted && hasTitle) {
            return taskRepository.findByTitleContainingIgnoreCase(title)
                    .stream()
                    .filter(task -> task.isCompleted() == completed)
                    .map(TaskResponseDTO::fromEntity)
                    .toList();
        } else if (hasCompleted) {
            return taskRepository.findByCompleted(completed)
                    .stream()
                    .map(TaskResponseDTO::fromEntity)
                    .toList();
        } else if (hasTitle) {
            return taskRepository.findByTitleContainingIgnoreCase(title)
                    .stream()
                    .map(TaskResponseDTO::fromEntity)
                    .toList();
        }

        return taskRepository.findAll()
                .stream()
                .map(TaskResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public TaskResponseDTO getTaskById(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarea no encontrada con ID: " + id));
        return TaskResponseDTO.fromEntity(task);
    }

    @Transactional
    public TaskResponseDTO createTask(TaskRequestDTO requestDTO) {
        if (taskRepository.count() >= maxTasks) {
            throw new IllegalStateException("Se ha alcanzado el límite de tareas en el sistema.");
        }
        Task task = new Task(requestDTO.title().trim(), requestDTO.description());
        Task saved = taskRepository.save(task);
        return TaskResponseDTO.fromEntity(saved);
    }

    @Transactional
    public TaskResponseDTO updateTask(Long id, TaskRequestDTO requestDTO) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarea no encontrada con ID: " + id));
        task.setTitle(requestDTO.title().trim());
        task.setDescription(requestDTO.description());
        Task updated = taskRepository.save(task);
        return TaskResponseDTO.fromEntity(updated);
    }

    @Transactional
    public TaskResponseDTO markAsCompleted(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarea no encontrada con ID: " + id));
        task.setCompleted(true);
        Task updated = taskRepository.save(task);
        return TaskResponseDTO.fromEntity(updated);
    }

    @Transactional
    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new ResourceNotFoundException("Tarea no encontrada con ID: " + id);
        }
        taskRepository.deleteById(id);
    }
}
