package com.yourname.filemng.controller;

import com.yourname.filemng.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;

    @GetMapping("/users")
    public String users(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        model.addAttribute("users", userService.findAll());
        model.addAttribute("currentEmail", userDetails.getUsername());
        return "admin/users";
    }

    @PostMapping("/users/{id}/role")
    public String updateRole(@PathVariable Long id,
                             @RequestParam String role,
                             @AuthenticationPrincipal UserDetails userDetails,
                             RedirectAttributes ra) {
        userService.updateRole(id, role);
        ra.addFlashAttribute("message", "ロールを変更しました。");
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/enabled")
    public String updateEnabled(@PathVariable Long id,
                                @RequestParam boolean enabled,
                                RedirectAttributes ra) {
        userService.updateEnabled(id, enabled);
        ra.addFlashAttribute("message", enabled ? "アカウントを有効化しました。" : "アカウントを無効化しました。");
        return "redirect:/admin/users";
    }
}
