package re.exam.todoApp.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import re.exam.todoApp.entity.Todo;
import re.exam.todoApp.repository.TodoRepository;

import java.util.Optional;

@Controller
public class TodoController {

    private final TodoRepository todoRepository;

    public TodoController(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    // Trang welcome
    @GetMapping("/welcome")
    public String showWelcome() {
        return "welcome";
    }

    @PostMapping("/owner")
    public String saveOwner(@RequestParam("ownerName") String ownerName,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        if (ownerName == null || ownerName.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("message", "Tên chủ sở hữu không được để trống");
            return "redirect:/welcome";
        }
        session.setAttribute("ownerName", ownerName.trim());
        return "redirect:/";
    }

    // Trang danh sách: chỉ cho vào nếu đã có ownerName trong Session
    @GetMapping("/")
    public String listTodos(HttpSession session, Model model) {
        String ownerName = (String) session.getAttribute("ownerName");
        if (ownerName == null || ownerName.isEmpty()) {
            return "redirect:/welcome";
        }

        model.addAttribute("ownerName", ownerName);
        model.addAttribute("todos", todoRepository.findAll());
        return "todos";
    }

    @GetMapping("/todos/new")
    public String showCreateForm(Model model, HttpSession session) {
        String ownerName = (String) session.getAttribute("ownerName");
        if (ownerName == null || ownerName.isEmpty()) {
            return "redirect:/welcome";
        }

        Todo todo = new Todo();
        todo.setStatus("NEW");
        todo.setPriority("MEDIUM");
        model.addAttribute("todo", todo);
        model.addAttribute("ownerName", ownerName);
        return "todo-form";
    }

    @PostMapping("/todos")
    public String saveTodo(
            @Valid @ModelAttribute("todo") Todo todo,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            HttpSession session,
            Model model
    ) {
        String ownerName = (String) session.getAttribute("ownerName");
        if (ownerName == null || ownerName.isEmpty()) {
            return "redirect:/welcome";
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("ownerName", ownerName);
            return "todo-form";
        }

        todoRepository.save(todo);
        redirectAttributes.addFlashAttribute("message", "Lưu task thành công!");
        return "redirect:/";
    }

    @GetMapping("/todos/edit/{id}")
    public String showEditForm(@PathVariable Long id,
                               Model model,
                               RedirectAttributes redirectAttributes,
                               HttpSession session) {
        String ownerName = (String) session.getAttribute("ownerName");
        if (ownerName == null || ownerName.isEmpty()) {
            return "redirect:/welcome";
        }

        Optional<Todo> optionalTodo = todoRepository.findById(id);
        if (optionalTodo.isEmpty()) {
            redirectAttributes.addFlashAttribute("message", "Không tìm thấy task với ID = " + id);
            return "redirect:/";
        }

        model.addAttribute("todo", optionalTodo.get());
        model.addAttribute("ownerName", ownerName);
        return "todo-form";
    }

    @GetMapping("/todos/delete/{id}")
    public String deleteTodo(@PathVariable Long id,
                             RedirectAttributes redirectAttributes,
                             HttpSession session) {
        String ownerName = (String) session.getAttribute("ownerName");
        if (ownerName == null || ownerName.isEmpty()) {
            return "redirect:/welcome";
        }

        if (todoRepository.existsById(id)) {
            todoRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("message", "Xóa task thành công!");
        } else {
            redirectAttributes.addFlashAttribute("message", "Task không tồn tại, không thể xóa!");
        }
        return "redirect:/";
    }
}
