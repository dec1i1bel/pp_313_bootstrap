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

//    LIST
    @GetMapping
    public String listUsers(
            @RequestParam(required = false) String role,
            Model model
    ) {
        if (role == null) {
            return "redirect:/admin?role=ROLE_ADMIN";
        }
        model.addAttribute("role", role);
        model.addAttribute("users", userService.findAll());
        return "admin";
    }

//    CREATE
    @GetMapping("/forms/new")
    public String createUserForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("roles", roleService.findAll());
        return "forms/new";
    }

    @PostMapping("/forms/new")
    public String createUser(
            @ModelAttribute("user") @Valid User user,
            BindingResult result, Model model,
            @RequestParam(name = "roleIds", required = false) List<Long> roleIds
    ) {
        if (result.hasErrors()) {
//            Юзеров не нужно добавлять, они уже есть в result через BindingResult
            model.addAttribute("roles", roleService.findAll());
            return "forms/new";
        }
        userService.add(user, roleIds);
        return "redirect:/admin";
    }

//    UPDATE
    @GetMapping("/{id}/edit")
    public String editUserForm(@PathVariable Long id, Model model) {
        model.addAttribute("user", userService.findById(id));
        model.addAttribute("roles", roleService.findAll());
        return "forms/new";
    }

    @PostMapping("/{id}")
    public String updateUser(
            @PathVariable Long id,
            @ModelAttribute("user") @Valid User user,
            BindingResult result, Model model,
            @RequestParam(name = "roleIds", required = false) List<Long> roleIds
    ) {
        if (result.hasErrors()) {
            model.addAttribute("roles", roleService.findAll());
            return "forms/new";
        }
        userService.update(user, roleIds);
        return "redirect:/admin";
    }

    //    DELETE
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        userService.delete(id);
        return "redirect:/admin";
    }
}
