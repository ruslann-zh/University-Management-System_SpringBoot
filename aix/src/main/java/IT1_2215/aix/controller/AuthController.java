package IT1_2215.aix.controller;

import IT1_2215.aix.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {
    @Autowired
    UserService userService;

    @GetMapping(value = "/login")
    @PreAuthorize("isAnonymous()")
    public String getLogin() {
        return "login";
    }

    @GetMapping("/getRegister")
    public String register() {
        return "register";  // Страница регистрации
    }
//
//    @PostMapping("/register")
//    public String registerPost(@RequestParam String username,
//                               @RequestParam String password) {
//        userService.registerUser(username, password);
//        return "redirect:/login";
//    }
}
