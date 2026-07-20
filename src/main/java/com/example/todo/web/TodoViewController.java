package com.example.todo.web;

import com.example.todo.common.SessionConst;
import com.example.todo.dto.TodoFormDto;
import com.example.todo.dto.TodoResponseDto;
import com.example.todo.exception.ResourceNotFoundException;
import com.example.todo.service.TodoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/todos")
@RequiredArgsConstructor
public class TodoViewController {

    private final TodoService todoService;

    @GetMapping
    public String list(@SessionAttribute(name = SessionConst.LOGIN_USER_ID) Long userId,
                        @RequestParam(defaultValue = "all") String status,
                        Model model) {
        Boolean completed = switch (status) {
            case "completed" -> Boolean.TRUE;
            case "active" -> Boolean.FALSE;
            default -> null;
        };

        List<TodoResponseDto> todos = todoService.getTodosForUser(userId, completed);
        model.addAttribute("todos", todos);
        model.addAttribute("status", status);
        return "todos/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        if (!model.containsAttribute("todoFormDto")) {
            model.addAttribute("todoFormDto", new TodoFormDto());
        }
        return "todos/form";
    }

    @PostMapping
    public String create(@SessionAttribute(name = SessionConst.LOGIN_USER_ID) Long userId,
                          @Valid @ModelAttribute TodoFormDto todoFormDto,
                          BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "todos/form";
        }
        todoService.createTodoForUser(userId, todoFormDto);
        return "redirect:/todos";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@SessionAttribute(name = SessionConst.LOGIN_USER_ID) Long userId,
                           @PathVariable Long id,
                           Model model) {
        TodoResponseDto todo = todoService.getTodoForUser(id, userId);

        TodoFormDto form = new TodoFormDto();
        form.setTitle(todo.getTitle());
        form.setCompleted(todo.isCompleted());

        model.addAttribute("todoFormDto", form);
        model.addAttribute("todoId", id);
        return "todos/form";
    }

    @PostMapping("/{id}")
    public String update(@SessionAttribute(name = SessionConst.LOGIN_USER_ID) Long userId,
                          @PathVariable Long id,
                          @Valid @ModelAttribute TodoFormDto todoFormDto,
                          BindingResult bindingResult,
                          Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("todoId", id);
            return "todos/form";
        }
        todoService.updateTodoForUser(id, userId, todoFormDto);
        return "redirect:/todos";
    }

    @PostMapping("/{id}/delete")
    public String delete(@SessionAttribute(name = SessionConst.LOGIN_USER_ID) Long userId,
                          @PathVariable Long id) {
        todoService.deleteTodoForUser(id, userId);
        return "redirect:/todos";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@SessionAttribute(name = SessionConst.LOGIN_USER_ID) Long userId,
                          @PathVariable Long id,
                          @RequestParam(defaultValue = "all") String status) {
        todoService.toggleCompleteForUser(id, userId);
        return "redirect:/todos?status=" + status;
    }

    /**
     * 존재하지 않거나 본인 소유가 아닌 할 일에 접근한 경우 목록으로 돌려보낸다.
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleNotFound(RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("errorMessage", "해당 할 일을 찾을 수 없습니다.");
        return "redirect:/todos";
    }
}
