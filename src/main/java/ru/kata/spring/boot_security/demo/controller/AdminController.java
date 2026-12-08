package ru.kata.spring.boot_security.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.kata.spring.boot_security.demo.model.User;
import ru.kata.spring.boot_security.demo.service.RoleService;
import ru.kata.spring.boot_security.demo.service.UserService;

import javax.validation.Valid;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final RoleService roleService;

    public AdminController(UserService userService, RoleService roleService) {
        this.userService = userService;
        this.roleService = roleService;
    }

    @GetMapping()
    public String listUsers(Model model) {
        model.addAttribute("roles", roleService.findAll());
        model.addAttribute("user", new User());
        model.addAttribute("users", userService.findAll());
        return "admin";
    }

    @PostMapping()
    public String createUser(
            @ModelAttribute("user") @Valid User user,
            BindingResult result, Model model,
            @RequestParam(name = "roleIds", required = false) List<Long> roleIds
    ) {
        if (result.hasErrors()) {
            model.addAttribute("roles", roleService.findAll());
            return "redirect:/admin";
        }
        userService.add(user, roleIds);
        return "redirect:/admin";
    }

    @PostMapping("/{id}/edit")
    public String updateUser(
            @ModelAttribute("user") @Valid User user,
            BindingResult result,
            @RequestParam(name = "roleIds", required = false) List<Long> roleIds
    ) {
        if (result.hasErrors()) {
            return "redirect:/admin";
        }
        userService.update(user, roleIds);
        return "redirect:/admin";
    }

    @PostMapping("/{id}/delete")
    public String deleteUser(@PathVariable("id") Long id) {
        userService.delete(id);
        return "redirect:/admin";
    }
}
