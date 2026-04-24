package com.yourname.filemng.controller;

import com.yourname.filemng.form.RegisterForm;
import com.yourname.filemng.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/register")
@RequiredArgsConstructor
public class RegisterController {

    private final UserService userService;

    @GetMapping
    public String showForm(Model model) {
        model.addAttribute("registerForm", new RegisterForm());
        return "register";
    }

    @PostMapping
    public String register(@Valid @ModelAttribute RegisterForm form,
                           BindingResult result,
                           Model model) {
        // パスワードの一致チェック
        if (!form.isPasswordMatching()) {
            result.rejectValue("confirmPassword", "error.confirmPassword", "パスワードが一致しません");
        }

        // メールアドレスの重複チェック
        if (userService.existsByEmail(form.getEmail())) {
            result.rejectValue("email", "error.email", "このメールアドレスはすでに登録されています");
        }

        if (result.hasErrors()) {
            return "register";
        }

        userService.register(form);
        return "redirect:/";
    }
}
