package com.zavarykin.spring_ai.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.scheduling.config.Task;
import org.springframework.stereotype.Component;

import com.zavarykin.spring_ai.task.DeletionRequest;
import com.zavarykin.spring_ai.task.DeveloperTask;
import com.zavarykin.spring_ai.task.DeveloperTaskService;
import com.zavarykin.spring_ai.task.TaskConfirmationService;

import java.util.List;

@Component
public class TaskTools {

    private static final Logger log = LoggerFactory.getLogger(TaskTools.class);
    
    private final DeveloperTaskService taskService;
    private final TaskConfirmationService taskConfirmationService;

    public TaskTools(
        DeveloperTaskService taskService, 
        TaskConfirmationService taskConfirmationService) {
        this.taskService = taskService;
        this.taskConfirmationService = taskConfirmationService;
    }

    @Tool(
        name = "findTasksByStatus",
        description = """
            Find developer tasks in the database by status.
            Allowed statuses: TODO, IN_PROGRESS, DONE.
            Returns up to 20 matching tasks.
            Use this tool when the user asks about
            task progress, pending or completed tasks.
            """
    )
    public List<DeveloperTask> findTasksByStatus(
        @ToolParam(description = "Task status: TODO, IN_PROGRESS or DONE") String status) {
        
        log.info("Tool called: findTasksByStatus({})", status);
        return taskService.findByStatus(status);
    }

    @Tool(
        name = "createTask",
        description = """
            Create a new developer task.
            The initial status is always TODO.
            Use only when the user explicitly requests
            creation of a new task.
            """)
    public DeveloperTask createTask(
        @ToolParam(description = "Task title, maximum 200 characters") String title,
        @ToolParam(description = "Detailed task description") String description) {
        
        log.info("Tool called: createTask");
        return taskService.createTask(title, description);
    }

    @Tool(
        name = "updateTaskStatus",
        description = """
            Update the status of an existing task.
            Allowed statuses: TODO, IN_PROGRESS, DONE.
            Never guess a task ID.
            Find the task or ask the user if the ID is unknown.
            Use only when the user requests a status change.
            """)
    public DeveloperTask updateTaskStatus(
        @ToolParam(description = "Existing task ID") long id,
        @ToolParam(description = "New task status") String status) {
        
        log.info("Tool called: updateTaskStatus({}, {})", id, status);
        return taskService.updateStatus(id, status);
    }

    @Tool(
        name = "findTaskById",
        description = "Find an existing developer task by its ID")
    public DeveloperTask findTaskById(
        @ToolParam(description = "Existing task ID") long id) {
        
        return taskService.findById(id);
    }

    @Tool(
        name = "requestTaskDeletion",
        description = """
            Request deletion of an existing task.
            This does not delete the task.
            Return the confirmation ID and task title to the user.
            Tell the user that explicit confirmation is required.
            Never claim that the task has already been deleted.
            """)
    public DeletionRequest requestTaskDeletion(
        @ToolParam(description = "ID of the task to delete") long taskId) {
    
        log.info("Tool called: requestTaskDeletion({})", taskId);

        return taskConfirmationService.requestDeletion(taskId);
    }
}
