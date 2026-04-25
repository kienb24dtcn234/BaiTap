package re.exam.todoApp.controller;

import re.exam.todoApp.entity.Todo;
import re.exam.todoApp.repository.TodoRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class TodoController {

    private final TodoRepository todoRepository;

    public TodoController(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    @GetMapping("/")
    public String listTodos(Model model) {
        model.addAttribute("todos", todoRepository.findAll());
        return "todos";
    }

    @GetMapping("/todos/new")
    public String showCreateForm(Model model) {
        Todo todo = new Todo();
        todo.setStatus("NEW");
        todo.setPriority("MEDIUM");
        model.addAttribute("todo", todo);
        return "todo-form";
    }

    @PostMapping("/todos")
    public String createTodo(
            @Valid @ModelAttribute("todo") Todo todo,
            BindingResult bindingResult
    ) {
        if (bindingResult.hasErrors()) {
            return "todo-form";
        }
        todoRepository.save(todo);
        return "redirect:/";
    }
}
