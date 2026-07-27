package com.example.todo.web;

import com.example.todo.common.SessionConst;
import com.example.todo.dto.LoginRequestDto;
import com.example.todo.dto.SignupRequestDto;
import com.example.todo.dto.UserRequestDto;
import com.example.todo.entity.User;
import com.example.todo.exception.DuplicateResourceException;
import com.example.todo.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;


import java.util.Optional;

@Controller
@RequiredArgsConstructor
@Slf4j

public class AuthController {

    private final UserService userService;

    @GetMapping("/signup")
    public String signupForm(Model model) {
        if (!model.containsAttribute("signupRequestDto")) {
            model.addAttribute("signupRequestDto", new SignupRequestDto());
        }
        return "auth/signup";
    }

    @PostMapping("/signup")
    public String signup(@Valid @ModelAttribute SignupRequestDto signupRequestDto,
                          BindingResult bindingResult,
                          Model model) {
        if (bindingResult.hasErrors()) {
            return "auth/signup";
        }
        if (!signupRequestDto.getPassword().equals(signupRequestDto.getPasswordConfirm())) {
            model.addAttribute("errorMessage", "비밀번호가 일치하지 않습니다.");
            return "auth/signup";
        }

        try {
            UserRequestDto request = new UserRequestDto();
            request.setEmail(signupRequestDto.getEmail());
            request.setPassword(signupRequestDto.getPassword());
            userService.createUser(request);
        } catch (DuplicateResourceException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "auth/signup";
        }

        return "redirect:/login?signup=success";
    }

    @GetMapping("/login")
    public String loginForm(@RequestParam(required = false) String redirectURL, Model model) {
        if (!model.containsAttribute("loginRequestDto")) {
            model.addAttribute("loginRequestDto", new LoginRequestDto());
        }
        model.addAttribute("redirectURL", redirectURL);
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(@ModelAttribute LoginRequestDto loginRequestDto,
                         @RequestParam(required = false) String redirectURL,
                         HttpServletRequest request,
                         Model model) {
        log.info("login() 진입, email={}", loginRequestDto.getEmail());  // ① 메서드 호출 확인
        Optional<User> userOpt = userService.authenticate(loginRequestDto.getEmail(), loginRequestDto.getPassword());

        if (userOpt.isEmpty()) {
            log.info("인증 실패, email={}", loginRequestDto.getEmail());  // ② 실패 분기 확인
            model.addAttribute("errorMessage", "이메일 또는 비밀번호가 올바르지 않습니다.");
            model.addAttribute("redirectURL", redirectURL);
            return "auth/login";
        }

        User user = userOpt.get();
        HttpSession session = request.getSession();
        session.setAttribute(SessionConst.LOGIN_USER_ID, user.getId());
        session.setAttribute(SessionConst.LOGIN_USER_EMAIL, user.getEmail());
        log.info("로그인 성공, userId={}", user.getId());  // ③ 성공 확인

        if (redirectURL != null && !redirectURL.isBlank() && !redirectURL.equals("/login")) {
            return "redirect:" + redirectURL;
        }
        return "redirect:/lotto";
    }

    @PostMapping("/logout")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/login";
    }
}
