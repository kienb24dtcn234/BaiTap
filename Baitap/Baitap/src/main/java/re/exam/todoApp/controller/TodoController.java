package re.exam.todoApp.controller;

import re.exam.todoApp.entity.Todo;
import re.exam.todoApp.repository.TodoRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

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
    public String saveTodo(
            @Valid @ModelAttribute("todo") Todo todo,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            return "todo-form";
        }

        todoRepository.save(todo);
        redirectAttributes.addFlashAttribute("message", "Lưu task thành công!");
        return "redirect:/";
    }

    @GetMapping("/todos/edit/{id}")
    public String showEditForm(@PathVariable Long id,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        Optional<Todo> optionalTodo = todoRepository.findById(id);
        if (optionalTodo.isEmpty()) {
            redirectAttributes.addFlashAttribute("message", "Không tìm thấy task với ID = " + id);
            return "redirect:/";
        }

        model.addAttribute("todo", optionalTodo.get());
        return "todo-form";
    }

    @GetMapping("/todos/delete/{id}")
    public String deleteTodo(@PathVariable Long id,
                             RedirectAttributes redirectAttributes) {
        if (todoRepository.existsById(id)) {
            todoRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("message", "Xóa task thành công!");
        } else {
            redirectAttributes.addFlashAttribute("message", "Task không tồn tại, không thể xóa!");
        }
        return "redirect:/";
    }
}
